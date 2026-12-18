package com.pranshulgg.weather_master_app.core.network.sources.weather.hko.json

import com.google.gson.annotations.SerializedName

data class HkoLocationForecastJson(
    @SerializedName("StationCode") val stationCode: String?,
    @SerializedName("DailyForecast") val dailyForecast: List<HkoDailyForecastJson>?,
    @SerializedName("HourlyWeatherForecast") val hourlyForecast: List<HkoHourlyForecastJson>?
)

data class HkoDailyForecastJson(
    @SerializedName("ForecastDate") val forecastDate: String?, // yyyyMMdd, HKT
    @SerializedName("ForecastChanceOfRain") val chanceOfRain: String?, // e.g. "60%"
    @SerializedName("ForecastDailyWeather") val weatherCode: Int?,
    @SerializedName("ForecastMaximumTemperature") val maxTemperature: Double?,
    @SerializedName("ForecastMinimumTemperature") val minTemperature: Double?
)

data class HkoHourlyForecastJson(
    @SerializedName("ForecastHour") val forecastHour: String?, // yyyyMMddHH, HKT
    @SerializedName("ForecastTemperature") val temperature: Double?,
    @SerializedName("ForecastRelativeHumidity") val relativeHumidity: Double?,
    @SerializedName("ForecastWindSpeed") val windSpeed: Double?, // km/h
    @SerializedName("ForecastWindDirection") val windDirection: Double?, // degrees
    // Only present every 3 hours - describes the 3 hours leading up to this one.
    @SerializedName("ForecastWeather") val weatherCode: Int?
)
