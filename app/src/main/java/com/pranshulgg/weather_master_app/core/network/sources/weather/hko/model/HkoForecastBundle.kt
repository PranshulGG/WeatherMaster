package com.pranshulgg.weather_master_app.core.network.sources.weather.hko.model

import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.HkoStation
import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.json.HkoCurrentJson
import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.json.HkoLocationForecastJson

data class HkoForecastBundle(
    val station: HkoStation,
    val forecast: HkoLocationForecastJson,
    val current: HkoCurrentJson?
)
