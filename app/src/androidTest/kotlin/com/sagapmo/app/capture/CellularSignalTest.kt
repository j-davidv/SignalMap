package com.sagapmo.app.capture

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.delay
import com.sagapmo.app.reading.ConnectionType
import android.util.Log
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class CellularSignalTest {
    @Test fun repeatedMobileCapturesReturnUsableSignalsWithoutSavingReadings() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val reader = AndroidSignalReader(context)
        assumeTrue((reader.currentConnection() as? ConnectionResult.Available)?.snapshot?.connectionType == ConnectionType.MOBILE)
        val failures = mutableListOf<String>()
        repeat(20) { attempt ->
            assertEquals(ConnectionType.MOBILE,
                (reader.currentConnection() as? ConnectionResult.Available)?.snapshot?.connectionType)
            when (val result = reader.read()) {
                is SignalResult.Available -> {
                    assertEquals(ConnectionType.MOBILE, result.sample.connectionType)
                    assertTrue(result.sample.rawSignalValue in 1..4)
                    assertTrue(requireNotNull(result.sample.signalAgeMillisAtCapture) in 0..60_000)
                    Log.i("SignalCaptureTest", "Capture ${attempt + 1}: level=${result.sample.rawSignalValue}, ageMillis=${result.sample.signalAgeMillisAtCapture}, generation=${result.sample.mobileGeneration}")
                }
                is SignalResult.Failed -> failures.add("Capture ${attempt + 1}: ${result.error}")
            }
            delay(750)
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test fun activeSubscriptionProvidesNativeSignalAndDisplayWithoutPhonePermission() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val subscription = SubscriptionManager.getActiveDataSubscriptionId()
        assumeTrue(SubscriptionManager.isValidSubscriptionId(subscription))
        assertEquals(PackageManager.PERMISSION_DENIED, context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE))
        val telephony = context.getSystemService(TelephonyManager::class.java).createForSubscriptionId(subscription)
        val (signal, display) = withTimeout(3000) { telephony.readMobileSignal() }
        assertNotNull(signal)
        assertNotNull(display)
        val details = requireNotNull(signal).cellularDetails("Test network", requireNotNull(display).networkType)
        assertEquals("Test network", details?.carrierName)
        assertEquals(display.networkType, details?.networkType)
        assertTrue(signal.timestampMillis >= 0)
    }
}
