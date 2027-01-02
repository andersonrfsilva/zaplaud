package br.com.xlinx.habblaud.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.plugins.sse.SSE
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UnsafeNumber
import platform.Foundation.*

@OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
internal actual fun httpClient(sse: Boolean): HttpClient = HttpClient(Darwin) {
    followRedirects = false
    expectSuccess = false
    engine {
        configureSession {
            setHTTPCookieStorage(null)
            setHTTPShouldSetCookies(false)
            setURLCredentialStorage(null)
            setURLCache(null)
            setRequestCachePolicy(NSURLRequestReloadIgnoringLocalCacheData)
            setHTTPMaximumConnectionsPerHost(12)
            setTimeoutIntervalForRequest(45.0)
        }
        configureRequest {
            setHTTPShouldHandleCookies(false)
            setCachePolicy(NSURLRequestReloadIgnoringLocalCacheData)
        }
        handleChallenge { _, _, challenge, complete ->
            if (challenge.protectionSpace.authenticationMethod == NSURLAuthenticationMethodServerTrust) {
                complete(NSURLSessionAuthChallengePerformDefaultHandling, null)
            } else {
                complete(NSURLSessionAuthChallengeCancelAuthenticationChallenge, null)
            }
        }
    }
    if (sse) install(SSE) { maxReconnectionAttempts = 0 }
}.also { if (sse) it.installBoundedSse() }
