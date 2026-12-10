package com.example.atmosalert.data.remote

data class WeatherDto(
    val locationName: String = "",
    val temperatureCelsius: Double = 0.0,
    val condition: String = "",
    val humidityPercent: Int = 0,
    val windSpeedKmh: Double = 0.0,
)
