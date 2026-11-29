package com.sagapmo.app.reading

enum class SignalClassification { EXCELLENT, GOOD, FAIR, WEAK, VERY_WEAK, UNAVAILABLE }

fun classifyWifi(rssi: Int): SignalClassification = when {
    rssi !in -126..-1 -> SignalClassification.UNAVAILABLE
    rssi >= -50 -> SignalClassification.EXCELLENT
    rssi >= -67 -> SignalClassification.GOOD
    rssi >= -75 -> SignalClassification.FAIR
    rssi >= -85 -> SignalClassification.WEAK
    else -> SignalClassification.VERY_WEAK
}

fun classifyLte(rsrp: Int?): SignalClassification = when {
    rsrp == null || rsrp !in -140..-43 -> SignalClassification.UNAVAILABLE
    rsrp >= -80 -> SignalClassification.EXCELLENT
    rsrp >= -90 -> SignalClassification.GOOD
    rsrp >= -100 -> SignalClassification.FAIR
    rsrp >= -110 -> SignalClassification.WEAK
    else -> SignalClassification.VERY_WEAK
}

// Derive display classifications from measurements so historical readings use the current thresholds.
val Reading.classification: SignalClassification
    get() = if (connectionType == ConnectionType.WIFI) classifyWifi(rawSignalValue)
        else classifyLte(cellularDetails?.lteRsrpDbm)
