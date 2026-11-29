package com.sagapmo.app.ui

import android.telephony.TelephonyManager.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import com.sagapmo.app.AppUiState
import com.sagapmo.app.reading.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AppTooltip(label: String, content: @Composable () -> Unit) {
    TooltipBox(positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = { PlainTooltip { Text(label) } }, state = rememberTooltipState(), content = content)
}

enum class AppSymbol(val data: String) {
    DELETE("M3,6 L21,6 M9,6 L9,3 L15,3 L15,6 M5,6 L6,21 L18,21 L19,6 M10,10 L10,17 M14,10 L14,17"),
    HOME("M4,10 L12,3 L20,10 L20,21 L14,21 L14,14 L10,14 L10,21 L4,21 Z"),
    SETTINGS("M9,3 L8.5,5 L6.5,6 L4.5,5.5 L2.5,8.5 L4,10 L4,13 L2.5,15 L4.5,18 L6.5,17.5 L8.5,18.5 L9,21 L15,21 L15.5,18.5 L17.5,17.5 L19.5,18 L21.5,15 L20,13 L20,10 L21.5,9 L19.5,6 L17.5,6.5 L15.5,5.5 L15,3 Z M15,12 A3,3 0,1 1,9 12 A3,3 0,1 1,15 12"),
    WIFI("M3,8.5 A14,14 0,0 1,21 8.5 M6,12 A9,9 0,0 1,18 12 M9,15.5 A4,4 0,0 1,15 15.5 M11,19 L13,19"),
    MOBILE("M4,20 L4,17 M9,20 L9,13 M14,20 L14,9 M19,20 L19,4"),
    MAP("M3,5 L9,3 L15,5 L21,3 L21,19 L15,21 L9,19 L3,21 Z M9,3 L9,19 M15,5 L15,21"),
    LIST("M8,6 L21,6 M8,12 L21,12 M8,18 L21,18 M3,6 L4,6 M3,12 L4,12 M3,18 L4,18"),
    PIN("M19,10 C19,15 12,21 12,21 C12,21 5,15 5,10 A7,7 0,1 1,19 10 Z M14.5,10 A2.5,2.5 0,1 1,9.5 10 A2.5,2.5 0,1 1,14.5 10"),
    NO_PIN("M17,16 C15,19 12,21 12,21 C12,21 5,15 5,10 A7,7 0,0 1,7 5 M11,3 A7,7 0,0 1,19 10 L19,11 M3,3 L21,21"),
    RECORD("M20.5,12 A8.5,8.5 0,1 1,3.5 12 A8.5,8.5 0,1 1,20.5 12 M15.5,12 A3.5,3.5 0,1 1,8.5 12 A3.5,3.5 0,1 1,15.5 12"),
    INFO("M21,12 A9,9 0,1 1,3 12 A9,9 0,1 1,21 12 M12,11 L12,17 M12,7 L12,7.5"),
    CLOSE("M6,6 L18,18 M6,18 L18,6"),
    TARGET("M12,2 L12,5 M12,19 L12,22 M2,12 L5,12 M19,12 L22,12 M19,12 A7,7 0,1 1,5 12 A7,7 0,1 1,19 12 M14.5,12 A2.5,2.5 0,1 1,9.5 12 A2.5,2.5 0,1 1,14.5 12"),
    CHECK("M5,12 L9,16 L19,6"),
    CHEVRON_DOWN("M6,9 L12,15 L18,9"),
    CHEVRON_UP("M6,15 L12,9 L18,15"),
}
@Composable fun AppIcon(symbol: AppSymbol, description: String? = null, modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    val vector = remember(symbol) {
        ImageVector.Builder(symbol.name, 24.dp, 24.dp, 24f, 24f)
            .addPath(PathParser().parsePathString(symbol.data).toNodes(), fill = null,
                stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round).build()
    }
    Icon(vector, description, modifier.size(24.dp), tint)
}
fun ConnectionType.label() = if (this == ConnectionType.WIFI) "Wi-Fi" else "Mobile"
fun MobileGeneration.label() = when (this) {
    MobileGeneration.TWO_G -> "2G"
    MobileGeneration.THREE_G -> "3G"
    MobileGeneration.FOUR_G -> "4G"
    MobileGeneration.FIVE_G -> "5G"
}
fun Reading.connectionLabel() = if (connectionType == ConnectionType.MOBILE && mobileGeneration != null)
    "Mobile · ${mobileGeneration.label()}" else connectionType.label()
@Suppress("DEPRECATION")
fun Int?.radioTypeLabel() = when (this) {
    NETWORK_TYPE_GPRS -> "GPRS"
    NETWORK_TYPE_EDGE -> "EDGE"
    NETWORK_TYPE_UMTS -> "UMTS"
    NETWORK_TYPE_CDMA -> "CDMA"
    NETWORK_TYPE_EVDO_0 -> "EVDO 0"
    NETWORK_TYPE_EVDO_A -> "EVDO A"
    NETWORK_TYPE_1xRTT -> "1xRTT"
    NETWORK_TYPE_HSDPA -> "HSDPA"
    NETWORK_TYPE_HSUPA -> "HSUPA"
    NETWORK_TYPE_HSPA -> "HSPA"
    NETWORK_TYPE_IDEN -> "iDEN"
    NETWORK_TYPE_EVDO_B -> "EVDO B"
    NETWORK_TYPE_LTE -> "LTE"
    NETWORK_TYPE_EHRPD -> "eHRPD"
    NETWORK_TYPE_HSPAP -> "HSPA+"
    NETWORK_TYPE_GSM -> "GSM"
    NETWORK_TYPE_TD_SCDMA -> "TD-SCDMA"
    19 -> "LTE CA"
    NETWORK_TYPE_NR -> "NR (5G)"
    else -> "Unavailable"
}
fun ConnectionType.symbol() = if (this == ConnectionType.WIFI) AppSymbol.WIFI else AppSymbol.MOBILE
fun SignalClassification.label() = name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
fun Reading.rawDisplay() = if (connectionType == ConnectionType.WIFI) "$rawSignalValue dBm"
    else cellularDetails?.lteRsrpDbm?.takeIf { classifyLte(it) != SignalClassification.UNAVAILABLE }
        ?.let { "$it dBm" } ?: "Signal unavailable"
fun Reading.fullTime(): String = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.LONG, FormatStyle.MEDIUM)
    .format(Instant.ofEpochMilli(capturedAtEpochMillis).atZone(ZoneId.systemDefault()))
fun Reading.shortTime(): String {
    val time = Instant.ofEpochMilli(capturedAtEpochMillis).atZone(ZoneId.systemDefault())
    val date = if (time.toLocalDate() == LocalDate.now()) "Today" else time.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    return "$date · ${time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))}"
}
fun NoLocationReason.explanation() = when (this) {
    NoLocationReason.PERMISSION_DENIED -> "Location permission unavailable. Saved without a pin."
    NoLocationReason.APPROXIMATE_ONLY -> "Precise location is needed for a campus pin. Saved without a pin."
    NoLocationReason.LOCATION_DISABLED -> "Location services are off. Saved without a pin."
    NoLocationReason.LOCATION_UNAVAILABLE -> "Location unavailable. Saved without a pin."
    NoLocationReason.LOCATION_STALE -> "Location was too old. Saved without a pin."
    NoLocationReason.LOCATION_INACCURATE -> "Location was too imprecise. Saved without a pin."
    NoLocationReason.LOCATION_TIMEOUT -> "Location timed out. Saved without a pin."
}
fun Reading.locationSummary(): String = when {
    latitude == null -> "No pin · ${noLocationReason?.explanation()?.removeSuffix(" Saved without a pin.") ?: "Location unavailable."}"
    locationManuallySet -> "On map · Set manually"
    noLocationReason in setOf(NoLocationReason.LOCATION_INACCURATE, NoLocationReason.APPROXIMATE_ONLY) -> "On map · Approximate location" + (accuracyMetres?.let { " (±${it.toInt()} m)" } ?: " (accuracy unknown)")
    else -> "On map · Accuracy ±${accuracyMetres?.toInt()} m"
}
@Composable fun ratingPair(rating: SignalClassification): Pair<Color, Color> = LocalRatingColors.current.let {
    when (rating) {
        SignalClassification.EXCELLENT -> it.good to it.goodBg
        SignalClassification.GOOD -> it.lime to it.limeBg
        SignalClassification.FAIR -> it.fair to it.fairBg
        SignalClassification.WEAK -> it.weak to it.weakBg
        SignalClassification.VERY_WEAK -> it.poor to it.poorBg
        SignalClassification.UNAVAILABLE -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceVariant
    }
}
@Composable fun RatingLabel(rating: SignalClassification) {
    val (ink, background) = ratingPair(rating)
    Surface(color = background, contentColor = ink, shape = RoundedCornerShape(5.dp)) {
        Row(Modifier.padding(horizontal = 7.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.size(6.dp).background(ink, RoundedCornerShape(3.dp)))
            Text(rating.label(), style = MaterialTheme.typography.labelSmall)
        }
    }
}
@Composable fun Filters(state: AppUiState, onFilter: (ConnectionType?) -> Unit, modifier: Modifier = Modifier) {
    FlowRow(modifier.fillMaxWidth().selectableGroup(), maxItemsInEachRow = 3,
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(null, ConnectionType.WIFI, ConnectionType.MOBILE).forEach { type ->
            val active = state.filter == type
            Surface(onClick = { onFilter(type) },
                modifier = Modifier.weight(1f).widthIn(min = 96.dp).heightIn(min = 48.dp)
                    .testTag("filter-${type?.name ?: "ALL"}").semantics { selected = active },
                shape = RoundedCornerShape(10.dp),
                color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                contentColor = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)) {
                Row(Modifier.padding(8.dp, 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically) {
                    if (type != null) AppIcon(type.symbol(), modifier = Modifier.size(18.dp))
                    Text(type?.label() ?: "All", style = MaterialTheme.typography.labelMedium)
                    Text(state.allReadings.count { type == null || it.connectionType == type }.toString(), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
@Composable fun SignalValue(reading: Reading, modifier: Modifier = Modifier) {
    val rsrp = reading.cellularDetails?.lteRsrpDbm?.takeIf { classifyLte(it) != SignalClassification.UNAVAILABLE }
    Text(buildAnnotatedString {
        if (reading.connectionType == ConnectionType.WIFI || rsrp != null) {
            append((if (reading.connectionType == ConnectionType.WIFI) reading.rawSignalValue else rsrp).toString())
            withStyle(SpanStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium)) { append(" dBm") }
        } else append(reading.rawDisplay())
        if (reading.downloadMbps != null) {
            withStyle(SpanStyle(fontSize = 18.sp, fontWeight = FontWeight.Normal)) { append("  ·  ") }
            append(String.format(Locale.US, "%.1f", reading.downloadMbps))
            withStyle(SpanStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium)) { append(" Mbps") }
        }
    }, modifier = modifier, style = MaterialTheme.typography.headlineLarge)
}
@Composable fun PrimaryAction(label: String, onClick: () -> Unit, enabled: Boolean = true, symbol: AppSymbol? = null) {
    Button(onClick, Modifier.fillMaxWidth().heightIn(min = 52.dp), enabled = enabled,
        shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(16.dp, 12.dp)) {
        if (symbol != null) { AppIcon(symbol); Spacer(Modifier.width(10.dp)) }
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}
@Composable fun EmptyState(title: String, message: String, action: String? = null, onAction: () -> Unit = {}) {
    Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (action != null) OutlinedButton(onAction, Modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(10.dp)) { Text(action) }
    }
}
