package com.pranshulgg.weather_master_app.core.network.sources.weather.hko.json

import com.google.gson.JsonElement

data class HkoCurrentJson(
    val icon: List<Int>?,
    val temperature: HkoPlaceReadingsJson?,
    val humidity: HkoPlaceReadingsJson?,
    // An object with a data list during the day, but the API doc allows "" when there's no
    // reading (e.g. at night) - kept as JsonElement so either shape parses.
    val uvindex: JsonElement?
)

data class HkoPlaceReadingsJson(
    val recordTime: String?,
    val data: List<HkoPlaceReadingJson>?
)

data class HkoPlaceReadingJson(
    val place: String?,
    val value: Double?
)
