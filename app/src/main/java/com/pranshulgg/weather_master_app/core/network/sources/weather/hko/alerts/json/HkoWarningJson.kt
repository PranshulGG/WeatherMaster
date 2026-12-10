package com.pranshulgg.weather_master_app.core.network.sources.weather.hko.alerts.json

data class HkoWarningSummaryEntryJson(
    val name: String?,
    val code: String?,
    val type: String?,
    val actionCode: String?,
    val issueTime: String?,
    val expireTime: String?,
    val updateTime: String?
)

data class HkoWarningInfoJson(
    val details: List<HkoWarningDetailJson>?
)

data class HkoWarningDetailJson(
    val contents: List<String>?,
    val warningStatementCode: String?,
    val subtype: String?,
    val updateTime: String?
)
