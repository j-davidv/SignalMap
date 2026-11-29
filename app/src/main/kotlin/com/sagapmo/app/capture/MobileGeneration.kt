package com.sagapmo.app.capture

import android.telephony.TelephonyCallback
import android.telephony.SignalStrength
import android.telephony.TelephonyDisplayInfo
import android.telephony.TelephonyDisplayInfo.*
import android.telephony.TelephonyManager
import android.telephony.TelephonyManager.*
import android.os.SystemClock
import android.util.Log
import com.sagapmo.app.reading.MobileGeneration
import com.sagapmo.app.reading.rateMobile
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

@Suppress("DEPRECATION")
internal fun mobileGeneration(networkType: Int, overrideNetworkType: Int): MobileGeneration? = when {
    overrideNetworkType == OVERRIDE_NETWORK_TYPE_NR_NSA ||
        overrideNetworkType == OVERRIDE_NETWORK_TYPE_NR_ADVANCED ||
        networkType == NETWORK_TYPE_NR -> MobileGeneration.FIVE_G
    networkType == NETWORK_TYPE_LTE -> MobileGeneration.FOUR_G
    networkType in listOf(NETWORK_TYPE_UMTS, NETWORK_TYPE_EVDO_0, NETWORK_TYPE_EVDO_A,
        NETWORK_TYPE_EVDO_B, NETWORK_TYPE_HSDPA, NETWORK_TYPE_HSUPA, NETWORK_TYPE_HSPA,
        NETWORK_TYPE_EHRPD, NETWORK_TYPE_HSPAP, NETWORK_TYPE_TD_SCDMA) -> MobileGeneration.THREE_G
    networkType in listOf(NETWORK_TYPE_GPRS, NETWORK_TYPE_EDGE, NETWORK_TYPE_CDMA,
        NETWORK_TYPE_1xRTT, NETWORK_TYPE_IDEN, NETWORK_TYPE_GSM) -> MobileGeneration.TWO_G
    else -> null
}

internal suspend fun TelephonyManager.readMobileSignal(): Pair<SignalStrength?, TelephonyDisplayInfo?> {
    val display = CompletableDeferred<TelephonyDisplayInfo>()
    val updates = callbackFlow {
        val callback = object : TelephonyCallback(), TelephonyCallback.DisplayInfoListener,
            TelephonyCallback.SignalStrengthsListener {
            override fun onDisplayInfoChanged(info: TelephonyDisplayInfo) {
                display.complete(info)
            }
            override fun onSignalStrengthsChanged(strength: SignalStrength) {
                trySend(strength)
            }
        }
        fun unregister() {
            try {
                unregisterTelephonyCallback(callback)
            } catch (error: RuntimeException) {
                Log.w("SignalCapture", "Callback cleanup failed: ${error.javaClass.simpleName}")
            }
        }
        try {
            registerTelephonyCallback({ it.run() }, callback)
        } catch (error: RuntimeException) {
            unregister()
            throw error
        }
        awaitClose { unregister() }
    }
    val signal = awaitUsableSignal(updates, { signalStrength }, { strength ->
        val now = SystemClock.elapsedRealtime()
        val usable = rateMobile(strength.level, strength.timestampMillis, now) != null
        if (!usable) Log.w("SignalCapture", "Rejected mobile signal: level=${strength.level}, ageMillis=${now - strength.timestampMillis}")
        usable
    }, { Log.w("SignalCapture", it) })
    return signal to
        (if (display.isCompleted) display.await() else null)
}
