package com.pranshulgg.weather_master_app.data.local.mapper.weather.sources.dwd.alerts

import com.pranshulgg.weather_master_app.core.model.domain.alerts.Alert
import com.pranshulgg.weather_master_app.core.model.weather.alerts.AlertSeverity
import com.pranshulgg.weather_master_app.core.network.sources.weather.dwd.json.DwdAlertsJson
import java.time.OffsetDateTime

/**
 * DWD alerts (via Bright Sky) implemented by https://github.com/reveler-hub
 *
 * Bright Sky gives every warning in both English and German, so German is used when the
 * app language is German and English otherwise.
 */
fun DwdAlertsJson.toDomain(locationId: String, language: String): List<Alert> {
    val german = language == "de"

    return alerts.orEmpty()
        .filter { it.status == null || it.status == "actual" }
        .mapNotNull { alert ->
            val event = (if (german) alert.eventDe else alert.eventEn)
                ?.takeIf { it.isNotBlank() }
                ?: alert.eventEn?.takeIf { it.isNotBlank() }
                ?: return@mapNotNull null

            val description = listOf(
                if (german) alert.descriptionDe else alert.descriptionEn,
                if (german) alert.instructionDe else alert.instructionEn
            ).filterNot { it.isNullOrBlank() }.joinToString("\n\n")

            Alert(
                locationId = locationId,
                // English event names come in lower case ("heavy snowfall")
                event = event.replaceFirstChar { it.uppercase() },
                severity = dwdAlertSeverity(alert.severity),
                // onset is when the weather itself starts; effective is when the warning was issued
                effective = (alert.onset ?: alert.effective)?.toEpochMillisOrNull(),
                expires = alert.expires?.toEpochMillisOrNull(),
                description = description,
                source = "Deutscher Wetterdienst",
                lastUpdatedInMilli = System.currentTimeMillis()
            )
        }
}

// DWD's four warning levels: 1 minor, 2 moderate, 3 severe, 4 extreme
private fun dwdAlertSeverity(severity: String?): AlertSeverity = when (severity) {
    "extreme" -> AlertSeverity.CRITICAL
    "severe" -> AlertSeverity.HIGH
    "moderate" -> AlertSeverity.MODERATE
    "minor" -> AlertSeverity.LOW
    else -> AlertSeverity.UNKNOWN
}

private fun String.toEpochMillisOrNull(): Long? {
    return try {
        OffsetDateTime.parse(this).toInstant().toEpochMilli()
    } catch (e: Exception) {
        null
    }
}
