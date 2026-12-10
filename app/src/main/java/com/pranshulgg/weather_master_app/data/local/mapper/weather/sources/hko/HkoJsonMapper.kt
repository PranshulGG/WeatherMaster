package com.pranshulgg.weather_master_app.data.local.mapper.weather.sources.hko

import com.pranshulgg.weather_master_app.core.model.astro.MoonPhase
import com.pranshulgg.weather_master_app.core.model.domain.location.Location
import com.pranshulgg.weather_master_app.core.model.domain.weather.Weather
import com.pranshulgg.weather_master_app.core.model.domain.weather.WeatherCurrent
import com.pranshulgg.weather_master_app.core.model.domain.weather.WeatherDaily
import com.pranshulgg.weather_master_app.core.model.domain.weather.WeatherHourly
import com.pranshulgg.weather_master_app.core.model.weather.WeatherCondition
import com.pranshulgg.weather_master_app.core.model.weather.wind.WindDirection
import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.HkoConditionMap
import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.json.HkoCurrentJson
import com.pranshulgg.weather_master_app.core.network.sources.weather.hko.model.HkoForecastBundle
import com.pranshulgg.weather_master_app.core.utils.formatters.getCurrentTimeFor
import com.pranshulgg.weather_master_app.core.utils.weather.astronomy.getMoonTimings
import com.pranshulgg.weather_master_app.core.utils.weather.astronomy.getSunTimings
import com.pranshulgg.weather_master_app.core.utils.weather.calculations.computeApparentTemperature
import com.pranshulgg.weather_master_app.core.utils.weather.forecast.findHourlyIndexForTime
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * Initial HKO integration implemented by https://github.com/reveler-hub
 */

// Every timestamp in HKO's location-specific forecast is Hong Kong local time with no offset
// (the forecast page itself reads them as local dates) - not the location's or device's zone.
private val HKT: ZoneId = ZoneId.of("Asia/Hong_Kong")
private val HOUR_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHH")
private val DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd")
private const val HOUR_MILLIS = 3_600_000L

// The forecast has no precipitation amounts at all (hourly or daily) and its only
// precipitation probability is per day, so hourly rain is 0.0 and hourly probability is null,
// same treatment JMA/IPMA/CWA use for the same gap.
fun HkoForecastBundle.toDomain(location: Location): Weather {

    val timezone = location.timezone
    val currentTime = getCurrentTimeFor(timezone)

    val hours = forecast.hourlyForecast.orEmpty()
        .mapNotNull { hour -> hour.forecastHour.toHourMillis()?.let { it to hour } }
        .sortedBy { it.first }
    val hourTimes = hours.map { it.first }

    // A weather code only appears every 3 hours and describes the 3 hours leading up to it
    // (the forecast page shows the code at H+3 across the H..H+2 columns), so each hour takes
    // the first code after it, within 3 hours.
    val codeTimes = hours.filter { it.second.weatherCode != null }
    fun conditionAt(time: Long): WeatherCondition {
        val code = codeTimes.firstOrNull { it.first > time && it.first - time <= 3 * HOUR_MILLIS }
            ?.second?.weatherCode
        return HkoConditionMap.getCondition(code)
    }

    val hourly = hours.map { (time, hour) ->
        WeatherHourly(
            temperature = hour.temperature,
            windSpeed = hour.windSpeed,
            windDirection = WindDirection.toWindDirectionFromDegrees(hour.windDirection?.roundToInt()),
            rain = 0.0,
            snowfall = null,
            uvIndex = null,
            pressureMsl = null,
            visibility = null,
            humidity = hour.relativeHumidity,
            dewPoint = null,
            weatherCondition = conditionAt(time),
            time = time,
            precipitationProbability = null
        )
    }

    val nearestHour = hourly.getOrNull(findHourlyIndexForTime(hourTimes, currentTime))

    // Current conditions: real observations from the Current Weather Report where it has a
    // reading for this station, otherwise the forecast's current hour.
    val observedTemp = current?.temperature?.data
        ?.firstOrNull { it.place == station.currentReportPlace }?.value
    val observedHumidity = current?.humidity?.data
        ?.firstOrNull { it.place == station.currentReportPlace }?.value

    val temperature = observedTemp ?: nearestHour?.temperature
    val humidity = observedHumidity ?: nearestHour?.humidity
    val windSpeed = nearestHour?.windSpeed

    // The report's icon list is territory-wide and can include codes that say nothing about
    // the sky (e.g. 82 Humid), so take the first meaningful one.
    val observedCondition = current?.icon.orEmpty()
        .map { HkoConditionMap.getCondition(it) }
        .firstOrNull { it != WeatherCondition.NO_CONDITION_FOUND }

    val days = forecast.dailyForecast.orEmpty()
        .mapNotNull { day -> day.forecastDate.toDayMillis()?.let { it to day } }
        .sortedBy { it.first }
    val dayTimes = days.map { it.first }

    val sunTimings = getSunTimings(dayTimes, timezone, location.latitude, location.longitude)
    val moonTimings = getMoonTimings(dayTimes, timezone, location.latitude, location.longitude)

    return Weather(
        location = location,
        current = WeatherCurrent(
            temperature = temperature,
            humidity = humidity,
            windSpeed = windSpeed,
            windDirection = nearestHour?.windDirection,
            pressureMsl = null,
            visibility = null,
            cloudCover = null,
            uvIndex = current.uvIndex(),
            weatherCondition = observedCondition
                ?: nearestHour?.weatherCondition
                ?: WeatherCondition.NO_CONDITION_FOUND,
            // HKO doesn't report apparent temperature - computed from its own temp/humidity/wind,
            // same as JMA/FMI/DWD/etc do for this gap.
            feelsLike = computeApparentTemperature(
                tempC = temperature,
                humidity = humidity,
                windMs = windSpeed?.let { it / 3.6 }
            ),
            dewPoint = null,
            utcOffsetSeconds = null,
            lastUpdatedInMilli = System.currentTimeMillis()
        ),
        hourly = hourly,
        daily = days.mapIndexed { index, (time, day) ->
            WeatherDaily(
                temperatureMin = day.minTemperature,
                temperatureMax = day.maxTemperature,
                windSpeed = null,
                windDirection = null,
                rainSum = 0.0,
                snowfallSum = null,
                uvIndexMax = null,
                weatherCondition = HkoConditionMap.getCondition(day.weatherCode),
                time = time,
                precipitationProbabilityMax = day.chanceOfRain?.trim()?.removeSuffix("%")
                    ?.toIntOrNull(),
                pressureMsl = null,
                visibility = null,
                humidity = null,
                dewPoint = null,
                sunrise = sunTimings.getOrNull(index)?.sunrise,
                sunset = sunTimings.getOrNull(index)?.sunset,
                dawn = sunTimings.getOrNull(index)?.dawn,
                dusk = sunTimings.getOrNull(index)?.dusk,
                moonrise = moonTimings.getOrNull(index)?.moonrise,
                moonset = moonTimings.getOrNull(index)?.moonset,
                moonPhase = moonTimings.getOrNull(index)?.phase ?: MoonPhase.UNKNOWN,
            )
        }
    )
}

private fun String?.toHourMillis(): Long? {
    if (this.isNullOrBlank()) return null
    return try {
        LocalDateTime.parse(this, HOUR_FORMAT).atZone(HKT).toInstant().toEpochMilli()
    } catch (e: Exception) {
        null
    }
}

private fun String?.toDayMillis(): Long? {
    if (this.isNullOrBlank()) return null
    return try {
        LocalDate.parse(this, DATE_FORMAT).atStartOfDay(HKT).toInstant().toEpochMilli()
    } catch (e: Exception) {
        null
    }
}

private fun HkoCurrentJson?.uvIndex(): Double? {
    val uv = this?.uvindex ?: return null
    if (!uv.isJsonObject) return null // "" when there's no reading
    return try {
        uv.asJsonObject.getAsJsonArray("data")?.firstOrNull()
            ?.asJsonObject?.get("value")?.asDouble
    } catch (e: Exception) {
        null
    }
}
