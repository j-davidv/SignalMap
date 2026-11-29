package com.sagapmo.app.capture

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withTimeoutOrNull

internal suspend fun <T : Any> awaitUsableSignal(
    updates: Flow<T>, cached: () -> T?, isUsable: (T) -> Boolean, log: (String) -> Unit,
): T? {
    var lastUpdate: T? = null
    val signal = try {
        withTimeoutOrNull(1_500) {
            updates.firstOrNull {
                lastUpdate = it
                isUsable(it).also { usable -> if (!usable) log("Ignoring unusable signal callback") }
            }
        }
    } catch (error: CancellationException) {
        throw error
    } catch (error: RuntimeException) {
        log("Signal callback failed: ${error.javaClass.simpleName}")
        null
    }
    if (signal != null) return signal
    val fallback = cached()
    if (fallback != null && isUsable(fallback)) {
        log("Using valid cached signal after callback unavailable or unusable")
        return fallback
    }
    log("No usable signal: callbackPresent=${lastUpdate != null}, cachePresent=${fallback != null}")
    return lastUpdate ?: fallback
}
