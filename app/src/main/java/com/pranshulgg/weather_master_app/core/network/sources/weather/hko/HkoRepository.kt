package com.pranshulgg.weather_master_app.core.network.sources.weather.hko

import com.pranshulgg.weather_master_app.core.model.domain.alerts.Alert
import com.pranshulgg.weather_master_app.core.model.domain.location.Location
import com.pranshulgg.weather_master_app.core.model.domain.weather.Weather
import com.pranshulgg.weather_master_app.core.model.sources.Source
import com.pranshulgg.weather_master_app.core.model.weather.FinishedWeatherResult
import com.pranshulgg.weather_master_app.core.model.weather.WeatherDataPack
import com.pranshulgg.weather_master_app.core.model.weather.alerts.AlertsDataPack
import com.pranshulgg.weather_master_app.core.model.weather.alerts.FinishedAlertsResult
import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.json.HkoCurrentJson
import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.model.HkoForecastBundle
import com.pranshulgg.weather_master_app.data.local.dao.alerts.AlertsDao
import com.pranshulgg.weather_master_app.data.local.dao.weather.WeatherContextDao
import com.pranshulgg.weather_master_app.data.local.dao.weather.WeatherDao
import com.pranshulgg.weather_master_app.data.local.mapper.weather.sources.hko.alerts.toDomain
import com.pranshulgg.weather_master_app.data.local.mapper.weather.sources.hko.toDomain
import com.pranshulgg.weather_master_app.data.repository.alerts.AlertCacheModel
import com.pranshulgg.weather_master_app.data.repository.capability.AirQualityCapability
import com.pranshulgg.weather_master_app.data.repository.capability.AlertCapability
import com.pranshulgg.weather_master_app.data.repository.capability.WeatherCapability
import com.pranshulgg.weather_master_app.data.repository.data.BaseRepository
import com.pranshulgg.weather_master_app.data.repository.weather.CacheModel
import javax.inject.Inject

/**
 * Initial HKO integration implemented by https://github.com/reveler-hub
 */
class HkoRepository @Inject constructor(
    val dao: WeatherContextDao,
    val weatherDao: WeatherDao,
    val api: HkoApi,
    val alertsDao: AlertsDao
) : BaseRepository() {

    override val weatherSource = Source.HKO
    override val alertSource = Source.HKO
    override val airQualitySource = Source.NONE

    override fun weatherCapability(): WeatherCapability? {
        return object : WeatherCapability {
            override suspend fun fetchAndProcess(
                location: Location,
                isManualRefresh: Boolean,
                isForceRefresh: Boolean,
                cacheModel: CacheModel
            ): WeatherDataPack {
                // The station list is fixed and small, so the nearest one is picked locally
                // with no lookup call and nothing to cache.
                val station = nearestHkoStation(location.latitude, location.longitude)

                val forecast = api.getLocationForecast(HkoApi.locationForecastUrl(station.code))

                // Real observations are a nice-to-have on top of the forecast - a failed
                // fetch falls back to the forecast's current hour rather than failing the refresh.
                val current = fetchCurrent()

                return WeatherDataPack(
                    weather = HkoForecastBundle(station, forecast, current).toDomain(location)
                )
            }

            override suspend fun saveToDb(data: WeatherDataPack, cacheModel: CacheModel) {
                useGenericSaveImplementationForWeather(
                    cacheModel.cachedHourly,
                    data.weather,
                    weatherDao
                )
            }

            override suspend fun saveAdditionalDataToDb(pack: WeatherDataPack) {}

            override fun finishedResult(data: Weather): FinishedWeatherResult {
                return FinishedWeatherResult(weather = data)
            }
        }
    }

    override fun alertCapability(): AlertCapability? {
        return object : AlertCapability {
            override suspend fun fetchAndProcess(
                location: Location,
                isManualRefresh: Boolean,
                isForceRefresh: Boolean,
                alertCacheModel: AlertCacheModel
            ): AlertsDataPack {
                // HKO warnings are territory-wide, so there's no per-location lookup.
                val summary = api.getWarningSummary()
                val info = if (summary.isEmpty()) null else api.getWarningInfo()

                return AlertsDataPack(alerts = summary.toDomain(location.id, info), location)
            }

            override suspend fun saveToDb(data: AlertsDataPack, alertCacheModel: AlertCacheModel) {
                useGenericSaveImplementationForAlerts(data, alertsDao, dao)
            }

            override fun finishedResult(data: List<Alert>): FinishedAlertsResult {
                return FinishedAlertsResult(alerts = data)
            }
        }
    }

    override fun airQualityCapability(): AirQualityCapability? = null

    private suspend fun fetchCurrent(): HkoCurrentJson? {
        return try {
            api.getCurrent()
        } catch (e: Exception) {
            null
        }
    }
}
