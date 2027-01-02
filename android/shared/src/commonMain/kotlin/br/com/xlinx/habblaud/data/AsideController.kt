package br.com.xlinx.habblaud.data

import io.ktor.http.encodeURLParameter
import io.ktor.http.encodeURLPathPart
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/** Pergunta do bate-papo paralelo (server/asides): `status` = queued | running | complete | failed | cancelled. */
data class AsideTurn(val id: String, val question: String, val answer: String, val status: String, val error: String? = null) {
    val running: Boolean get() = status == "queued" || status == "running"
}

data class AsideTopic(val id: String, val createdAt: Long, val turns: List<AsideTurn>)

/**
 * Estado da folha do bate-papo paralelo de um agente do omp. `topicId` null = a conversa mais recente; `fresh` = o
 * próximo envio abre uma conversa nova. `error` é o texto do servidor (ou `"network"` sem resposta dele).
 */
data class AsideState(
    val agentId: String? = null,
    val topics: List<AsideTopic> = emptyList(),
    val topicId: String? = null,
    val fresh: Boolean = false,
    val loading: Boolean = false,
    val sending: Boolean = false,
    val error: String? = null,
) {
    val topic: AsideTopic? get() = if (fresh) null else topics.firstOrNull { it.id == topicId } ?: topics.firstOrNull()
    val running: Boolean get() = topics.any { topic -> topic.turns.any { it.running } }
}

/** Limites do servidor (shared/asides.ts). */
const val ASIDE_QUESTION_MAX = 20_000
private const val ASIDE_POLL_MS = 700L
private const val ASIDE_RETRY_MS = 3_000L

internal fun parseAsideTopic(o: JsonObject): AsideTopic? {
    val id = o.string("id") ?: return null
    val createdAt = o["createdAt"]?.let { runCatching { it.jsonPrimitive.longOrNull }.getOrNull() } ?: 0L
    val turns = o.objects("turns").mapNotNull { t ->
        AsideTurn(t.string("id") ?: return@mapNotNull null, t.string("question").orEmpty(), t.string("answer").orEmpty(), t.string("status") ?: return@mapNotNull null, t.string("error"))
    }
    return AsideTopic(id, createdAt, turns)
}

/**
 * Bate-papo paralelo (/api/asides): perguntas ao agente do omp que não entram na conversa dele. Consulta o servidor
 * ao abrir e a cada 0,7 s enquanto alguma pergunta está em andamento, como a janela lateral da página.
 */
class AsideController(
    private val request: suspend (String, String?) -> String,
    private val scope: CoroutineScope,
    private val unauthorized: () -> Unit,
    private val requestJson: (suspend (String, JsonObject?) -> String)? = null,
) {
    constructor(api: HabblaudApi, scope: CoroutineScope, unauthorized: () -> Unit) :
        this({ path, body -> api.request(path, body?.let { wireJson.parseToJsonElement(it).jsonObject }) }, scope, unauthorized, { path, body -> api.request(path, body) })

    private suspend fun callEndpoint(path: String, body: JsonObject? = null): String =
        if (requestJson != null) requestJson.invoke(path, body) else request(path, body?.toString())
    private val mutable = MutableStateFlow(AsideState())
    val state: StateFlow<AsideState> = mutable
    private var poller: Job? = null
    private var askJob: Job? = null
    private var paused = false

    fun open(agentId: String) {
        paused = false
        askJob?.cancel(); askJob = null
        poller?.cancel(); poller = null
        mutable.value = AsideState(agentId = agentId, loading = true)
        poll()
    }

    fun close() {
        paused = false
        askJob?.cancel(); askJob = null
        poller?.cancel(); poller = null
        mutable.value = AsideState()
    }

    /** App em segundo plano: para de consultar, mas mantém o agente e a conversa para a volta. */
    fun pause() {
        paused = true
        askJob?.cancel(); askJob = null
        poller?.cancel(); poller = null
        mutable.update { it.copy(sending = false) }
    }

    fun resume() {
        paused = false
        if (mutable.value.agentId != null) poll()
    }

    fun retry() {
        if (mutable.value.agentId == null) return
        paused = false
        mutable.update { it.copy(loading = true, error = null) }
        poll()
    }

    fun choose(topicId: String) { mutable.update { it.copy(topicId = topicId, fresh = false, error = null) } }

    fun startNew() { mutable.update { it.copy(fresh = true, error = null) } }

    fun ask(question: String, onAccepted: () -> Unit = {}) {
        val current = mutable.value
        val agentId = current.agentId ?: return
        val text = question.trim()
        if (text.isEmpty() || text.length > ASIDE_QUESTION_MAX || current.sending || current.topic?.turns?.any { it.running } == true) return
        val topicId = current.topic?.id
        mutable.update { it.copy(sending = true, error = null) }
        askJob?.cancel()
        askJob = scope.launch {
            val result = callJson(agentId) { callEndpoint("/api/asides", buildJsonObject { put("agentId", agentId); put("question", text); topicId?.let { put("topicId", it) } }) }
            val topic = (result?.get("topic") as? JsonObject)?.let(::parseAsideTopic)
            if (mutable.value.agentId != agentId) return@launch
            mutable.update { now ->
                if (now.agentId != agentId) now
                else if (topic == null) now.copy(sending = false)
                else now.copy(sending = false, topics = listOf(topic) + now.topics.filter { it.id != topic.id }, topicId = topic.id, fresh = false)
            }
            if (topic != null) {
                onAccepted()
                poll()
            }
        }
    }

    fun cancel() {
        val current = mutable.value
        val agentId = current.agentId ?: return
        val topic = current.topic ?: return
        scope.launch {
            call(agentId) { callEndpoint("/api/asides/${topic.id.encodeURLPathPart()}/cancel", buildJsonObject { put("agentId", agentId) }) } ?: return@launch
            poll()
        }
    }

    /** Consulta agora e repete enquanto houver pergunta em andamento. */
    private fun poll() {
        if (paused) return
        // Uma consulta já no ar pode ter saído antes da pergunta/parada: `dirty` faz o laço consultar de novo.
        dirty = true
        if (poller?.isActive == true) return
        val agentId = mutable.value.agentId ?: return
        poller = scope.launch {
            while (true) {
                dirty = false
                val parsed = callJson(agentId) { callEndpoint("/api/asides?agentId=${agentId.encodeURLParameter()}") }
                if (mutable.value.agentId != agentId) return@launch
                val topics = parsed?.objects("topics")?.mapNotNull(::parseAsideTopic)
                mutable.update { now ->
                    if (now.agentId != agentId) now
                    else if (topics == null) now.copy(loading = false)
                    else now.copy(loading = false, topics = topics, error = null)
                }
                if (dirty) continue
                if (topics == null) {
                    if (!mutable.value.running) break
                    delay(ASIDE_RETRY_MS)
                    continue
                }
                if (!mutable.value.running) break
                delay(ASIDE_POLL_MS)
            }
        }
    }
    private var dirty = false

    /** Uma chamada que devolve JSON; falha vira `error` no estado (do mesmo agente) e devolve null. */
    private suspend fun callJson(agentId: String, block: suspend () -> String): JsonObject? = try {
        parseJsonObject(block())
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        if (e is ApiException && e.status == 401) unauthorized()
        val message = (e as? ApiException)?.detail ?: "network"
        mutable.update { if (it.agentId == agentId) it.copy(error = message) else it }
        null
    }

    /** Uma chamada; falha vira `error` no estado (do mesmo agente) e devolve null. */
    private suspend fun call(agentId: String, block: suspend () -> String): String? = try {
        block()
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        if (e is ApiException && e.status == 401) unauthorized()
        mutable.update { if (it.agentId == agentId) it.copy(error = (e as? ApiException)?.detail ?: "network") else it }
        null
    }
}
