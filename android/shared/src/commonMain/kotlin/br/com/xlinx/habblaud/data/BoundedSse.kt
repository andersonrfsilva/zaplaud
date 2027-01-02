package br.com.xlinx.habblaud.data

import io.ktor.client.HttpClient
import io.ktor.client.utils.HttpRequestIsReadyForSending
import io.ktor.client.request.ResponseAdapter
import io.ktor.client.request.ResponseAdapterAttributeKey
import io.ktor.util.AttributeKey
import io.ktor.utils.io.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.io.IOException

internal const val SSE_READ_IDLE_MS = 45_000L
internal const val SSE_ALERTS_READ_IDLE_MS = 75_000L
internal val sseReadIdleMs = AttributeKey<Long>("habblaud-sse-read-idle-ms")

internal class SseLimitException : IllegalStateException("SSE event too large")

/** Counts raw bytes only. Ktor remains the sole SSE decoder and dispatcher. */
internal class SseFrameLimit(private val maximum: Int) {
    private var eventBytes = 0
    private var lineBytes = 0
    private var carriageReturn = false
    fun accept(byte: Byte) {
        val value = byte.toInt() and 255
        if (carriageReturn && value == 10) { carriageReturn = false; return }
        carriageReturn = false
        if (value == 13 || value == 10) {
            if (lineBytes == 0) eventBytes = 0
            lineBytes = 0
            carriageReturn = value == 13
        } else {
            if (++eventBytes > maximum) throw SseLimitException()
            lineBytes++
        }
    }
    fun accept(buffer: ByteArray, count: Int) {
        var eb = eventBytes
        var lb = lineBytes
        var cr = carriageReturn
        val max = maximum
        var i = 0
        while (i < count) {
            val value = buffer[i].toInt() and 255
            i++
            if (cr && value == 10) { cr = false; continue }
            cr = false
            if (value == 13 || value == 10) {
                if (lb == 0) eb = 0
                lb = 0
                cr = value == 13
            } else {
                if (++eb > max) {
                    eventBytes = eb; lineBytes = lb; carriageReturn = cr
                    throw SseLimitException()
                }
                lb++
            }
        }
        eventBytes = eb
        lineBytes = lb
        carriageReturn = cr
    }
}

@OptIn(InternalAPI::class)
internal fun HttpClient.installBoundedSse() {
    monitor.subscribe(HttpRequestIsReadyForSending) { request ->
        val adapter = request.attributes.getOrNull(ResponseAdapterAttributeKey) ?: return@subscribe
        val readIdleMs = request.attributes.getOrNull(sseReadIdleMs)
            ?: if (request.url.parameters["view"] == "alerts") SSE_ALERTS_READ_IDLE_MS else SSE_READ_IDLE_MS
        request.attributes.put(ResponseAdapterAttributeKey, ResponseAdapter { data, status, headers, input, content, context ->
            val output = ByteChannel(autoFlush = true)
            CoroutineScope(context).launch {
                val limit = SseFrameLimit(ConversationState.MAX_BYTES)
                val buffer = ByteArray(32 * 1024)
                try {
                    while (true) {
                        val count = try {
                            withTimeout(readIdleMs) { input.readAvailable(buffer) }
                        } catch (_: TimeoutCancellationException) {
                            throw IOException("SSE idle timeout")
                        }
                        if (count < 0) break
                        limit.accept(buffer, count)
                        output.writeFully(buffer, 0, count)
                    }
                    output.close()
                } catch (cause: Throwable) { output.close(cause) }
                finally { input.cancel() }
            }
            adapter.adapt(data, status, headers, output, content, context)
        })
    }
}
