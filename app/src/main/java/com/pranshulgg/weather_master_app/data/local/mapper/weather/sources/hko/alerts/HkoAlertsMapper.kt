package com.pranshulgg.weather_master_app.data.local.mapper.weather.sources.hko.alerts

import com.pranshulgg.weather_master_app.core.model.domain.alerts.Alert
import com.pranshulgg.weather_master_app.core.model.weather.alerts.AlertSeverity
import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.alerts.json.HkoWarningInfoJson
import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.alerts.json.HkoWarningSummaryEntryJson
import java.time.OffsetDateTime

private const val HKO_NAME = "Hong Kong Observatory"

// warnsum is keyed by warning statement code (WRAIN, WTCSGNL, ...) with the specific signal in
// "code" (WRAINR, TC8NE, ...). warningInfo carries the full text, matched on the same key.
fun Map<String, HkoWarningSummaryEntryJson>.toDomain(
    locationId: String,
    info: HkoWarningInfoJson?
): List<Alert> {
    return entries
        .filter { (_, warning) -> warning.actionCode != "CANCEL" && warning.code != "CANCEL" }
        .map { (statementCode, warning) ->
            val event = listOfNotNull(warning.name, warning.type)
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString(" - ")
                .ifBlank { statementCode }

            val description = info?.details
                ?.firstOrNull { it.warningStatementCode == statementCode }
                ?.contents.orEmpty()
                .joinToString("\n\n") { it.trim() }

            Alert(
                locationId = locationId,
                event = event,
                severity = hkoWarningSeverity(warning.code ?: statementCode),
                effective = warning.issueTime.toEpochMillisOrNull(),
                expires = warning.expireTime.toEpochMillisOrNull(),
                description = description,
                source = HKO_NAME,
                lastUpdatedInMilli = System.currentTimeMillis()
            )
        }
}

private fun hkoWarningSeverity(code: String): AlertSeverity = when (code) {
    "TC10", "WRAINB", "WTMW" -> AlertSeverity.CRITICAL
    "TC9", "TC8NE", "TC8SE", "TC8NW", "TC8SW", "WRAINR", "WFIRER" -> AlertSeverity.HIGH
    "TC3", "WRAINA", "WL", "WFNTSA", "WTS", "WMSGNL", "WHOT", "WCOLD", "WFIREY" ->
        AlertSeverity.MODERATE
    "TC1", "WFROST" -> AlertSeverity.LOW
    else -> AlertSeverity.UNKNOWN
}

private fun String?.toEpochMillisOrNull(): Long? {
    if (this.isNullOrBlank()) return null
    return try {
        OffsetDateTime.parse(this).toInstant().toEpochMilli()
    } catch (e: Exception) {
        null
    }
}
