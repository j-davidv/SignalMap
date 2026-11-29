package com.sagapmo.app.capture

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SignalAcquisitionTest {
    @Test fun ignoresInvalidUpdatesUntilValidSignalArrivesAndClosesListener() = runTest {
        var closed = false
        val updates = flow {
            try {
                emit(0)
                delay(100)
                emit(3)
                awaitCancellation()
            } finally { closed = true }
        }
        assertEquals(3, awaitUsableSignal(updates, { error("Cache not needed") }, { it in 1..4 }, {}))
        assertTrue(closed)
    }

    @Test fun invalidCallbackFallsBackToValidCacheAfterBoundedWait() = runTest {
        val updates = flow { emit(0); awaitCancellation() }
        assertEquals(4, awaitUsableSignal(updates, { 4 }, { it in 1..4 }, {}))
        assertEquals(1500L, testScheduler.currentTime)
    }

    @Test fun missingCallbacksUseCacheAndCloseListenerOnTimeout() = runTest {
        var closed = false
        val updates = flow<Int> { try { awaitCancellation() } finally { closed = true } }
        assertEquals(2, awaitUsableSignal(updates, { 2 }, { it in 1..4 }, {}))
        assertTrue(closed)
    }

    @Test fun callbackErrorUsesCacheAndLogsExceptionType() = runTest {
        val logs = mutableListOf<String>()
        val updates = flow<Int> { throw SecurityException("Sensitive detail") }
        assertEquals(3, awaitUsableSignal(updates, { 3 }, { it in 1..4 }, logs::add))
        assertTrue(logs.any { "SecurityException" in it })
        assertFalse(logs.any { "Sensitive detail" in it })
    }

    @Test fun unusableCacheDoesNotReplaceLastCallbackAndIsLogged() = runTest {
        val logs = mutableListOf<String>()
        assertEquals(0, awaitUsableSignal(flow { emit(0) }, { -1 }, { it in 1..4 }, logs::add))
        assertTrue(logs.any { "No usable" in it })
    }

    @Test fun absentSignalStaysAbsent() = runTest {
        assertNull(awaitUsableSignal(flow<Int> {}, { null }, { it in 1..4 }, {}))
    }

    @Test fun staleAndFutureCallbacksWaitForFreshCache() = runTest {
        val updates = flow { emit(3 to 0L); emit(4 to 100_001L); awaitCancellation() }
        assertEquals(2 to 99_000L, awaitUsableSignal(updates, { 2 to 99_000L },
            { com.sagapmo.app.reading.rateMobile(it.first, it.second, 100_000L) != null }, {}))
    }

    @Test fun cancellationPropagatesWithoutReadingCache() = runTest {
        try {
            awaitUsableSignal(flow<Int> { throw CancellationException("Cancelled") },
                { error("Cancelled capture must not read cache") }, { it in 1..4 }, {})
            fail("Cancellation must propagate")
        } catch (_: CancellationException) { }
    }
}
