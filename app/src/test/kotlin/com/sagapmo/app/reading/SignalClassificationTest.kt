package com.sagapmo.app.reading

import org.junit.Assert.*
import org.junit.Test

class SignalClassificationTest {
    @Test fun wifiThresholdBoundariesMatchSuppliedChart() {
        listOf(-1 to SignalClassification.EXCELLENT, -50 to SignalClassification.EXCELLENT,
            -51 to SignalClassification.GOOD, -67 to SignalClassification.GOOD,
            -68 to SignalClassification.FAIR, -75 to SignalClassification.FAIR,
            -76 to SignalClassification.WEAK, -85 to SignalClassification.WEAK,
            -86 to SignalClassification.VERY_WEAK, -126 to SignalClassification.VERY_WEAK).forEach {
            assertEquals("Wi-Fi ${it.first}", it.second, classifyWifi(it.first))
        }
        listOf(Int.MIN_VALUE, -127, 0, 1, Int.MAX_VALUE).forEach {
            assertEquals(SignalClassification.UNAVAILABLE, classifyWifi(it))
        }
    }

    @Test fun lteThresholdBoundariesMatchSuppliedChart() {
        listOf(-43 to SignalClassification.EXCELLENT, -80 to SignalClassification.EXCELLENT,
            -81 to SignalClassification.GOOD, -90 to SignalClassification.GOOD,
            -91 to SignalClassification.FAIR, -100 to SignalClassification.FAIR,
            -101 to SignalClassification.WEAK, -110 to SignalClassification.WEAK,
            -111 to SignalClassification.VERY_WEAK, -140 to SignalClassification.VERY_WEAK).forEach {
            assertEquals("LTE ${it.first}", it.second, classifyLte(it.first))
        }
        listOf(null, Int.MIN_VALUE, -141, -42, 0, Int.MAX_VALUE).forEach {
            assertEquals(SignalClassification.UNAVAILABLE, classifyLte(it))
        }
    }

    @Test fun savedWifiUsesRawMeasurementInsteadOfLegacyRating() {
        assertEquals(SignalClassification.EXCELLENT, reading(ConnectionType.WIFI, -50).classification)
        assertEquals(SignalClassification.WEAK, reading(ConnectionType.WIFI, -80).classification)
    }

    @Test fun mobileUsesLteRsrpEvenWhenAndroidBarsAnd5gLabelDiffer() {
        val reading = reading(ConnectionType.MOBILE, 4).copy(mobileGeneration = MobileGeneration.FIVE_G,
            cellularDetails = CellularDetails(lteRsrpDbm = -107, nrSsRsrpDbm = -75))
        assertEquals(SignalClassification.WEAK, reading.classification)
    }

    @Test fun missingLteIsUnavailableRatherThanEstimatedFromBarsOrNr() {
        val reading = reading(ConnectionType.MOBILE, 4)
        assertEquals(SignalClassification.UNAVAILABLE, reading.classification)
        assertEquals(SignalClassification.UNAVAILABLE,
            reading.copy(cellularDetails = CellularDetails(nrSsRsrpDbm = -75)).classification)
    }

    private fun reading(type: ConnectionType, raw: Int) = Reading("sample", 1000, type, raw,
        if (type == ConnectionType.WIFI) SignalUnit.DBM else SignalUnit.ANDROID_LEVEL,
        Rating.GOOD, if (type == ConnectionType.MOBILE) 1000 else null,
        null, null, null, null, NoLocationReason.PERMISSION_DENIED)
}
