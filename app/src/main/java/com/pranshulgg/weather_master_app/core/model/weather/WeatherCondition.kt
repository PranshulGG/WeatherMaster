package com.pranshulgg.weather_master_app.core.model.weather

import android.content.Context
import com.pranshulgg.weather_master_app.R
import com.pranshulgg.weather_master_app.core.model.domain.weather.WeatherDaily


// TODO: WINDY, BLIZZARD, TORNADO, HURRICANE
/**
 * SLEET AND HAIL is supported but not mapped to many sources yet
 * TODO: FIX IT
 */
enum class WeatherCondition {
    CLEAR_SKY,
    OVERCAST,
    PARTLY_CLOUDY,
    HEAVY_RAIN,
    HEAVY_SNOW,
    LIGHT_SNOW,
    LIGHT_RAIN,
    MOSTLY_CLEAR,
    SNOW,
    THUNDERSTORM,
    VERY_HOT,
    VERY_COLD,
    FOG_HAZE,

    RAIN,

    SLEET,
    HAIL,
    MIXED_PRECIPITATION,

    NO_CONDITION_FOUND,

    // USED FOR DAILY
    CLEAR_WITH_CLOUDY,
    CLEAR_WITH_RAIN,
    CLEAR_WITH_SNOW,

    CLOUDY_WITH_CLEAR,
    CLOUDY_WITH_RAIN,
    CLOUDY_WITH_SNOW,

    RAIN_WITH_CLEAR,
    RAIN_WITH_CLOUDY,
    RAIN_WITH_SNOW,

    SNOW_WITH_CLEAR,
    SNOW_WITH_CLOUDY,
    SNOW_WITH_RAIN,

    CLEAR_THEN_CLOUDY,
    CLEAR_THEN_RAIN,
    CLEAR_THEN_SNOW,

    CLOUDY_THEN_CLEAR,
    CLOUDY_THEN_RAIN,
    CLOUDY_THEN_SNOW,

    RAIN_THEN_CLEAR,
    RAIN_THEN_CLOUDY,
    RAIN_THEN_SNOW,

    SNOW_THEN_CLEAR,
    SNOW_THEN_CLOUDY,
    SNOW_THEN_RAIN

}


// ------- MAP TO ICONS -------

fun WeatherCondition.toIcon(daily: WeatherDaily? = null, targetTimeMilli: Long): Int {
    val isDay = if (daily != null && daily.sunrise != null && daily.sunset != null) {
        targetTimeMilli in daily.sunrise..daily.sunset
    } else {
        true
    }

    return when (this) {
        WeatherCondition.CLEAR_SKY -> if (isDay) R.drawable.weather_clear_day else R.drawable.weather_clear_night

        WeatherCondition.OVERCAST -> R.drawable.weather_overcast

        WeatherCondition.PARTLY_CLOUDY -> if (isDay) R.drawable.weather_partly_cloudy_day else R.drawable.weather_partly_cloudy_night

        WeatherCondition.HEAVY_RAIN -> R.drawable.weather_heavy_rain
        WeatherCondition.LIGHT_RAIN -> R.drawable.weather_light_rain

        WeatherCondition.LIGHT_SNOW -> if (isDay) R.drawable.weather_light_snow_day else R.drawable.weather_light_snow_night
        WeatherCondition.SNOW -> R.drawable.weather_snow
        WeatherCondition.HEAVY_SNOW -> R.drawable.weather_heavy_snow


        WeatherCondition.MOSTLY_CLEAR -> if (isDay) R.drawable.weather_mostly_clear_day else R.drawable.weather_mostly_clear_night


        WeatherCondition.THUNDERSTORM -> R.drawable.weather_thunderstorm

        WeatherCondition.VERY_HOT -> R.drawable.weather_very_hot
        WeatherCondition.VERY_COLD -> R.drawable.weather_very_cold

        WeatherCondition.FOG_HAZE -> R.drawable.weather_haze_fog_dust_smoke

        WeatherCondition.RAIN -> R.drawable.weather_rain

        WeatherCondition.SLEET, WeatherCondition.HAIL -> R.drawable.weather_sleet_hail

        WeatherCondition.MIXED_PRECIPITATION -> R.drawable.weather_mixed_precipitation

        WeatherCondition.CLEAR_WITH_CLOUDY -> R.drawable.clear_with_cloudy
        WeatherCondition.CLEAR_WITH_RAIN -> R.drawable.clear_with_rain
        WeatherCondition.CLEAR_WITH_SNOW -> R.drawable.clear_with_snow

        WeatherCondition.CLOUDY_WITH_CLEAR -> R.drawable.cloudy_with_clear
        WeatherCondition.CLOUDY_WITH_RAIN -> R.drawable.cloudy_with_rain
        WeatherCondition.CLOUDY_WITH_SNOW -> R.drawable.cloudy_with_snow

        WeatherCondition.RAIN_WITH_CLEAR -> R.drawable.rain_with_clear
        WeatherCondition.RAIN_WITH_CLOUDY -> R.drawable.rain_with_cloudy
        WeatherCondition.RAIN_WITH_SNOW -> R.drawable.rain_with_snow

        WeatherCondition.SNOW_WITH_CLEAR -> R.drawable.snow_with_clear
        WeatherCondition.SNOW_WITH_CLOUDY -> R.drawable.snow_with_cloudy
        WeatherCondition.SNOW_WITH_RAIN -> R.drawable.snow_with_rain

        WeatherCondition.CLEAR_THEN_CLOUDY -> R.drawable.clear_then_cloudy
        WeatherCondition.CLEAR_THEN_RAIN -> R.drawable.clear_then_rain
        WeatherCondition.CLEAR_THEN_SNOW -> R.drawable.clear_then_snow

        WeatherCondition.CLOUDY_THEN_CLEAR -> R.drawable.cloudy_then_clear
        WeatherCondition.CLOUDY_THEN_RAIN -> R.drawable.cloudy_then_rain
        WeatherCondition.CLOUDY_THEN_SNOW -> R.drawable.cloudy_then_snow

        WeatherCondition.RAIN_THEN_CLEAR -> R.drawable.rain_then_clear
        WeatherCondition.RAIN_THEN_CLOUDY -> R.drawable.rain_then_cloudy
        WeatherCondition.RAIN_THEN_SNOW -> R.drawable.rain_then_snow

        WeatherCondition.SNOW_THEN_CLEAR -> R.drawable.snow_then_clear
        WeatherCondition.SNOW_THEN_CLOUDY -> R.drawable.snow_then_cloudy
        WeatherCondition.SNOW_THEN_RAIN -> R.drawable.snow_then_rain

        WeatherCondition.NO_CONDITION_FOUND -> R.drawable.weather_not_available


    }

}


// ------- MAP TO LABEL -------


fun WeatherCondition.toLabel(context: Context): String {

    return when (this) {
        WeatherCondition.CLEAR_SKY -> context.getString(R.string.weather_clear_sky)

        WeatherCondition.OVERCAST -> context.getString(R.string.weather_overcast)

        WeatherCondition.PARTLY_CLOUDY -> context.getString(R.string.weather_partly_cloudy)

        WeatherCondition.HEAVY_RAIN -> context.getString(R.string.weather_heavy_rain)
        WeatherCondition.LIGHT_RAIN -> context.getString(R.string.weather_light_rain)

        WeatherCondition.LIGHT_SNOW -> context.getString(R.string.weather_light_snow)
        WeatherCondition.SNOW -> context.getString(R.string.weather_snow)
        WeatherCondition.HEAVY_SNOW -> context.getString(R.string.weather_heavy_snow)


        WeatherCondition.MOSTLY_CLEAR -> context.getString(R.string.weather_mostly_clear)


        WeatherCondition.THUNDERSTORM -> context.getString(R.string.weather_thunderstorm)

        WeatherCondition.VERY_HOT -> context.getString(R.string.weather_very_hot)
        WeatherCondition.VERY_COLD -> context.getString(R.string.weather_very_cold)

        WeatherCondition.FOG_HAZE -> context.getString(R.string.weather_haze)

        WeatherCondition.RAIN -> context.getString(R.string.weather_rain)

        WeatherCondition.SLEET -> context.getString(R.string.weather_sleet)
        WeatherCondition.HAIL -> context.getString(R.string.weather_hail)
        WeatherCondition.MIXED_PRECIPITATION -> context.getString(R.string.weather_mixed_precipitation)

        WeatherCondition.CLEAR_WITH_CLOUDY -> context.getString(R.string.weather_clear_with_cloudy)
        WeatherCondition.CLEAR_WITH_RAIN -> context.getString(R.string.weather_clear_with_rain)
        WeatherCondition.CLEAR_WITH_SNOW -> context.getString(R.string.weather_clear_with_snow)

        WeatherCondition.CLOUDY_WITH_CLEAR -> context.getString(R.string.weather_cloudy_with_clear)
        WeatherCondition.CLOUDY_WITH_RAIN -> context.getString(R.string.weather_cloudy_with_rain)
        WeatherCondition.CLOUDY_WITH_SNOW -> context.getString(R.string.weather_cloudy_with_snow)

        WeatherCondition.RAIN_WITH_CLEAR -> context.getString(R.string.weather_rain_with_clear)
        WeatherCondition.RAIN_WITH_CLOUDY -> context.getString(R.string.weather_rain_with_cloudy)
        WeatherCondition.RAIN_WITH_SNOW -> context.getString(R.string.weather_rain_with_snow)

        WeatherCondition.SNOW_WITH_CLEAR -> context.getString(R.string.weather_snow_with_clear)
        WeatherCondition.SNOW_WITH_CLOUDY -> context.getString(R.string.weather_snow_with_cloudy)
        WeatherCondition.SNOW_WITH_RAIN -> context.getString(R.string.weather_snow_with_rain)

        WeatherCondition.CLEAR_THEN_CLOUDY -> context.getString(R.string.weather_clear_then_cloudy)
        WeatherCondition.CLEAR_THEN_RAIN -> context.getString(R.string.weather_clear_then_rain)
        WeatherCondition.CLEAR_THEN_SNOW -> context.getString(R.string.weather_clear_then_snow)

        WeatherCondition.CLOUDY_THEN_CLEAR -> context.getString(R.string.weather_cloudy_then_clear)
        WeatherCondition.CLOUDY_THEN_RAIN -> context.getString(R.string.weather_cloudy_then_rain)
        WeatherCondition.CLOUDY_THEN_SNOW -> context.getString(R.string.weather_cloudy_then_snow)

        WeatherCondition.RAIN_THEN_CLEAR -> context.getString(R.string.weather_rain_then_clear)
        WeatherCondition.RAIN_THEN_CLOUDY -> context.getString(R.string.weather_rain_then_cloudy)
        WeatherCondition.RAIN_THEN_SNOW -> context.getString(R.string.weather_rain_then_snow)

        WeatherCondition.SNOW_THEN_CLEAR -> context.getString(R.string.weather_snow_then_clear)
        WeatherCondition.SNOW_THEN_CLOUDY -> context.getString(R.string.weather_snow_then_cloudy)
        WeatherCondition.SNOW_THEN_RAIN -> context.getString(R.string.weather_snow_then_rain)

        WeatherCondition.NO_CONDITION_FOUND -> context.getString(R.string.weather_no_condition)


    }

}

/**
 * Froggy v2 integration by https://github.com/gietabhi10
 * Google Weather illustrations from https://gitlab.com/bignutty/google-weather-icons/-/tree/main/froggie/v2/mobile/sm_l
 */
fun WeatherCondition.toFroggy(daily: WeatherDaily? = null, targetTimeMilli: Long): Int {
    val isDay = if (daily != null && daily.sunrise != null && daily.sunset != null) {
        targetTimeMilli in daily.sunrise..daily.sunset
    } else {
        true
    }

    fun scene(day: Int, night: Int) = if (isDay) day else night

    return when (this) {
        WeatherCondition.CLEAR_SKY ->
            scene(R.drawable.froggy_clear_day, R.drawable.froggy_clear_night)
        WeatherCondition.MOSTLY_CLEAR ->
            scene(R.drawable.froggy_mostly_clear_day, R.drawable.froggy_mostly_clear_night)
        WeatherCondition.PARTLY_CLOUDY ->
            scene(R.drawable.froggy_partly_cloudy_day, R.drawable.froggy_partly_cloudy_night)
        WeatherCondition.OVERCAST ->
            scene(R.drawable.froggy_overcast_day, R.drawable.froggy_overcast_night)
        WeatherCondition.FOG_HAZE ->
            scene(R.drawable.froggy_haze_day, R.drawable.froggy_haze_night)

        WeatherCondition.LIGHT_RAIN ->
            scene(R.drawable.froggy_light_rain_day, R.drawable.froggy_light_rain_night)
        WeatherCondition.RAIN, WeatherCondition.HEAVY_RAIN ->
            scene(R.drawable.froggy_rain_day, R.drawable.froggy_rain_night)
        WeatherCondition.THUNDERSTORM ->
            scene(R.drawable.froggy_thunder_day, R.drawable.froggy_thunder_night)

        WeatherCondition.LIGHT_SNOW ->
            scene(R.drawable.froggy_light_snow_day, R.drawable.froggy_light_snow_night)
        WeatherCondition.SNOW, WeatherCondition.HEAVY_SNOW ->
            scene(R.drawable.froggy_snow_day, R.drawable.froggy_snow_night)
        WeatherCondition.MIXED_PRECIPITATION ->
            scene(R.drawable.froggy_mixed_precip_day, R.drawable.froggy_mixed_precip_night)
        // The v2 set only has a daytime hail and sleet scene.
        WeatherCondition.SLEET, WeatherCondition.HAIL ->
            scene(R.drawable.froggy_sleet_hail_day, R.drawable.froggy_mixed_precip_night)

        WeatherCondition.VERY_HOT ->
            scene(R.drawable.froggy_extreme_day, R.drawable.froggy_extreme_night)
        WeatherCondition.VERY_COLD ->
            scene(R.drawable.froggy_freezing_day, R.drawable.froggy_freezing_night)

        else -> R.drawable.froggy_no_condition_found
    }
}
