package com.pranshulgg.weather_master_app.core.model.weather

import com.pranshulgg.weather_master_app.R
import com.pranshulgg.weather_master_app.core.model.astro.MoonPhase
import com.pranshulgg.weather_master_app.core.model.domain.weather.WeatherDaily
import org.junit.Assert.assertEquals
import org.junit.Test

class FroggyTest {
    private val daily = WeatherDaily(
        temperatureMin = null,
        temperatureMax = null,
        windSpeed = null,
        windDirection = null,
        rainSum = 0.0,
        snowfallSum = null,
        uvIndexMax = null,
        weatherCondition = WeatherCondition.CLEAR_SKY,
        time = 0L,
        precipitationProbabilityMax = null,
        pressureMsl = null,
        visibility = null,
        humidity = null,
        dewPoint = null,
        sunrise = 100L,
        sunset = 200L,
        moonrise = null,
        moonset = null,
        moonPhase = MoonPhase.NEW_MOON,
        dawn = null,
        dusk = null
    )

    @Test
    fun usesDaySceneFromSunriseThroughSunset() {
        val condition = WeatherCondition.PARTLY_CLOUDY
        assertEquals(R.drawable.froggy_partly_cloudy_night, condition.toFroggy(daily, 99L))
        assertEquals(R.drawable.froggy_partly_cloudy_day, condition.toFroggy(daily, 100L))
        assertEquals(R.drawable.froggy_partly_cloudy_day, condition.toFroggy(daily, 200L))
        assertEquals(R.drawable.froggy_partly_cloudy_night, condition.toFroggy(daily, 201L))
    }

    @Test
    fun defaultsToDayWithoutCompleteSunTimes() {
        val condition = WeatherCondition.CLEAR_SKY
        for (forecast in listOf(null, daily.copy(sunrise = null), daily.copy(sunset = null))) {
            assertEquals(R.drawable.froggy_clear_day, condition.toFroggy(forecast, 0L))
        }
    }

    @Test
    fun selectsPrecipitationScenesByTypeAndIntensity() {
        assertScenes(WeatherCondition.LIGHT_SNOW, R.drawable.froggy_light_snow_day, R.drawable.froggy_light_snow_night)
        assertScenes(WeatherCondition.HEAVY_SNOW, R.drawable.froggy_snow_day, R.drawable.froggy_snow_night)
        assertScenes(WeatherCondition.LIGHT_RAIN, R.drawable.froggy_light_rain_day, R.drawable.froggy_light_rain_night)
        assertScenes(WeatherCondition.HEAVY_RAIN, R.drawable.froggy_rain_day, R.drawable.froggy_rain_night)
        for (condition in listOf(WeatherCondition.HAIL, WeatherCondition.SLEET)) {
            assertScenes(condition, R.drawable.froggy_sleet_hail_day, R.drawable.froggy_mixed_precip_night)
        }
    }

    @Test
    fun usesFroggyArtworkForExtremeTemperaturesAndUnknownWeather() {
        assertScenes(WeatherCondition.VERY_HOT, R.drawable.froggy_extreme_day, R.drawable.froggy_extreme_night)
        assertScenes(WeatherCondition.VERY_COLD, R.drawable.froggy_freezing_day, R.drawable.froggy_freezing_night)
        val fallback = R.drawable.froggy_no_condition_found
        assertScenes(WeatherCondition.NO_CONDITION_FOUND, fallback, fallback)
        assertScenes(WeatherCondition.CLEAR_THEN_RAIN, fallback, fallback)
    }

    private fun assertScenes(condition: WeatherCondition, day: Int, night: Int) {
        assertEquals("$condition during the day", day, condition.toFroggy(daily, 150L))
        assertEquals("$condition at night", night, condition.toFroggy(daily, 250L))
    }
}
