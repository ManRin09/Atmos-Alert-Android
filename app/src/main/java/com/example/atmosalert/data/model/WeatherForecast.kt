package com.example.atmosalert.data.model

data class WeatherForecast(
    val locationName: String = "",
    val temperatureCelsius: Double = 0.0,
    val condition: String = "",
    val humidityPercent: Int = 0,
    val windSpeedKmh: Double = 0.0,
)
