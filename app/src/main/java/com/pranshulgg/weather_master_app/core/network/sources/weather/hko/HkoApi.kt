package com.pranshulgg.weather_master_app.core.network.sources.weather.hko

import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.alerts.json.HkoWarningInfoJson
import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.alerts.json.HkoWarningSummaryEntryJson
import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.json.HkoCurrentJson
import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.json.HkoLocationForecastJson
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

// Official Open Data API (no key):
// https://www.hko.gov.hk/en/weatherAPI/doc/files/HKO_Open_Data_API_Documentation.pdf
interface HkoApi {

    // Current Weather Report - real observations, refreshed hourly.
    @GET("weather.php")
    suspend fun getCurrent(
        @Query("dataType") dataType: String = "rhrread",
        @Query("lang") lang: String = "en"
    ): HkoCurrentJson

    // Weather Warning Summary - one entry per active warning type, empty object when none.
    @GET("weather.php")
    suspend fun getWarningSummary(
        @Query("dataType") dataType: String = "warnsum",
        @Query("lang") lang: String = "en"
    ): Map<String, HkoWarningSummaryEntryJson>

    // Weather Warning Information - full text of each active warning.
    @GET("weather.php")
    suspend fun getWarningInfo(
        @Query("dataType") dataType: String = "warningInfo",
        @Query("lang") lang: String = "en"
    ): HkoWarningInfoJson

    // Location-specific forecast behind HKO's "Automatic Regional Weather Forecast" map
    // (https://maps.weather.gov.hk/ocf/index_e.html). Not part of the documented Open Data API,
    // but it's the only HKO product with an hourly forecast. JSON despite the .xml extension.
    @GET
    suspend fun getLocationForecast(@Url url: String): HkoLocationForecastJson

    companion object {
        const val BASE_URL = "https://data.weather.gov.hk/weatherAPI/opendata/"

        fun locationForecastUrl(stationCode: String) =
            "https://maps.weather.gov.hk/ocf/dat/$stationCode.xml"

        fun create(): HkoApi {

            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(HkoApi::class.java)
        }
    }
}
