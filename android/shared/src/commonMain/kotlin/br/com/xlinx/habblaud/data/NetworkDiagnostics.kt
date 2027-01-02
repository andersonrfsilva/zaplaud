package br.com.xlinx.habblaud.data

import io.ktor.util.date.getTimeMillis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

data class NetworkEvent(
    val timestampMs: Long,
    val stream: String,
    val event: String,
    val status: Int? = null,
    val errorType: String? = null,
    val backoffMs: Long? = null,
)

private const val MAX_NETWORK_EVENTS = 200
private val ALLOWED_STREAMS = setOf("reader", "terminal", "alerts", "http")
private val ALLOWED_EVENTS = setOf("connected", "disconnected", "reconnecting", "failure", "timeout", "parse_error", "wakeup")
private val ERROR_TYPE_PATTERN = Regex("^[A-Za-z_][A-Za-z0-9_]{0,63}$")

internal fun sanitizeErrorType(value: String?): String? =
    value?.takeIf { ERROR_TYPE_PATTERN.matches(it) }

internal fun streamLabelForPath(path: String): String = when {
    path.contains("/terminal") -> "terminal"
    path.contains("view=alerts") || path.contains("/alerts") -> "alerts"
    path.contains("view=reader") || path.contains("/stream") -> "reader"
    else -> "http"
}

/**
 * Buffer circular local e sanitizado de eventos de rede.
 * Nunca armazena URLs, hosts, cookies, tokens, cabeçalhos ou mensagens de exceção.
 */
object NetworkDiagnostics {
    private val events = MutableStateFlow<List<NetworkEvent>>(emptyList())

    fun record(
        stream: String,
        event: String,
        status: Int? = null,
        errorType: String? = null,
        backoffMs: Long? = null,
        timestampMs: Long = getTimeMillis(),
    ) {
        val entry = NetworkEvent(
            timestampMs = timestampMs,
            stream = stream.takeIf { it in ALLOWED_STREAMS } ?: "unknown",
            event = event.takeIf { it in ALLOWED_EVENTS } ?: "unknown",
            status = status,
            errorType = sanitizeErrorType(errorType),
            backoffMs = backoffMs?.coerceAtLeast(0L),
        )
        events.update { current ->
            val drop = (current.size + 1 - MAX_NETWORK_EVENTS).coerceAtLeast(0)
            ArrayList<NetworkEvent>(minOf(current.size + 1, MAX_NETWORK_EVENTS)).apply {
                for (i in drop until current.size) add(current[i])
                add(entry)
            }
        }
    }

    internal fun snapshot(): List<NetworkEvent> = events.value

    fun format(): String = events.value.joinToString("\n") { entry ->
        buildString {
            append(entry.timestampMs)
            append(" stream=").append(entry.stream)
            append(" event=").append(entry.event)
            entry.status?.let { append(" status=").append(it) }
            entry.errorType?.let { append(" errorType=").append(it) }
            entry.backoffMs?.let { append(" backoffMs=").append(it) }
        }
    }

    fun clear() {
        events.value = emptyList()
    }
}
