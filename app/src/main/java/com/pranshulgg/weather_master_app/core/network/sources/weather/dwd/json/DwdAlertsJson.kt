package com.pranshulgg.weather_master_app.core.network.sources.weather.dwd.json

import com.google.gson.annotations.SerializedName

data class DwdAlertsJson(
    val alerts: List<DwdAlertJson>?
)

data class DwdAlertJson(
    val effective: String?,
    val onset: String?,
    val expires: String?,
    val severity: String?,
    val status: String?,
    @SerializedName("event_en") val eventEn: String?,
    @SerializedName("event_de") val eventDe: String?,
    @SerializedName("description_en") val descriptionEn: String?,
    @SerializedName("description_de") val descriptionDe: String?,
    @SerializedName("instruction_en") val instructionEn: String?,
    @SerializedName("instruction_de") val instructionDe: String?
)
