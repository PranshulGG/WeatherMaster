package com.pranshulgg.weather_master_app.core.network.sources.weather.hko

/**
 * The 16 automatic weather stations that HKO's location-specific forecast covers with a full
 * ~9-day hourly series (the page's own ALL_STATIONS list also has 11 urban points, but those
 * only carry ~3.5 days of hourly data, so they're left out). Coordinates are the ones each
 * station's forecast file reports about itself.
 *
 * [currentReportPlace] is the station's name in the Current Weather Report (rhrread), which
 * lists places by name only - null for stations that report has no temperature for.
 */
data class HkoStation(
    val code: String,
    val latitude: Double,
    val longitude: Double,
    val currentReportPlace: String?
)

val HKO_STATIONS = listOf(
    HkoStation("CCH", 22.201, 114.027, null), // Cheung Chau
    HkoStation("HKA", 22.309, 113.922, "Chek Lap Kok"),
    HkoStation("HKO", 22.302, 114.174, "Hong Kong Observatory"),
    HkoStation("HKS", 22.245, 114.174, "Wong Chuk Hang"),
    HkoStation("JKB", 22.316, 114.256, "Tseung Kwan O"),
    HkoStation("LFS", 22.469, 113.984, "Lau Fau Shan"),
    HkoStation("PEN", 22.291, 114.043, null), // Peng Chau
    HkoStation("SEK", 22.436, 114.085, "Shek Kong"),
    HkoStation("SHA", 22.403, 114.210, "Sha Tin"),
    HkoStation("SKG", 22.376, 114.274, "Sai Kung"),
    HkoStation("TKL", 22.529, 114.157, "Ta Kwu Ling"),
    HkoStation("TPO", 22.4482, 114.177, "Tai Po"),
    HkoStation("TUN", 22.386, 113.964, "Tuen Mun"),
    HkoStation("TY1", 22.3443, 114.110, "Tsing Yi"),
    HkoStation("WGL", 22.182, 114.303, null), // Waglan Island
    HkoStation("SSH", 22.502, 114.111, null), // Sheung Shui
)

fun nearestHkoStation(latitude: Double, longitude: Double): HkoStation {
    return HKO_STATIONS.minBy { station ->
        val results = FloatArray(1)
        android.location.Location.distanceBetween(
            latitude, longitude, station.latitude, station.longitude, results
        )
        results[0]
    }
}
