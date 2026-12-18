package com.pranshulgg.weather_master_app.core.network.sources.weather.hko

import com.pranshulgg.weather_master_app.core.model.weather.WeatherCondition

// HKO weather icon codes: https://www.hko.gov.hk/textonly/v2/explain/wxicon_e.htm
// The location-specific forecast also uses 7xx night codes that vary by moon phase - per the
// forecast page's own labels, 7x1 is "Mainly Cloudy" (same as 76) and 7x2 "Mainly Fine" (77).
object HkoConditionMap {
    fun getCondition(code: Int?): WeatherCondition {
        if (code != null && code >= 700) {
            return when (code % 10) {
                1 -> getCondition(76)
                2 -> getCondition(77)
                else -> WeatherCondition.NO_CONDITION_FOUND
            }
        }
        return when (code) {
            50, 70, 71, 72, 73, 74, 75 -> WeatherCondition.CLEAR_SKY // Sunny / Fine (night)
            51, 77 -> WeatherCondition.MOSTLY_CLEAR // Sunny Periods / Mainly Fine
            52, 76 -> WeatherCondition.PARTLY_CLOUDY // Sunny Intervals / Mainly Cloudy
            53, 54, 62 -> WeatherCondition.LIGHT_RAIN // Showers / Light Rain
            60, 61 -> WeatherCondition.OVERCAST // Cloudy / Overcast
            63 -> WeatherCondition.RAIN
            64 -> WeatherCondition.HEAVY_RAIN
            65 -> WeatherCondition.THUNDERSTORM
            83, 84, 85 -> WeatherCondition.FOG_HAZE // Fog / Mist / Haze
            90 -> WeatherCondition.VERY_HOT
            93 -> WeatherCondition.VERY_COLD
            // 80 Windy, 81 Dry, 82 Humid, 91 Warm, 92 Cool say nothing about the sky
            else -> WeatherCondition.NO_CONDITION_FOUND
        }
    }
}
