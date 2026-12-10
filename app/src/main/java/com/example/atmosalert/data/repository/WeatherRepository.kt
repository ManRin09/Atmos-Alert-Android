package com.example.atmosalert.data.repository

import com.example.atmosalert.data.model.WeatherForecast
import com.example.atmosalert.data.remote.WeatherApiService
import com.example.atmosalert.data.remote.WeatherDto

class WeatherRepository(
    private val apiService: WeatherApiService? = null,
) {
    suspend fun getForecastSample(
        latitude: Double = 0.0,
        longitude: Double = 0.0,
    ): WeatherForecast {
        val dto = apiService?.getCurrentWeather(latitude, longitude)
        return dto?.toDomain() ?: WeatherForecast()
    }

    private fun WeatherDto.toDomain(): WeatherForecast = WeatherForecast(
        locationName = locationName,
        temperatureCelsius = temperatureCelsius,
        condition = condition,
        humidityPercent = humidityPercent,
        windSpeedKmh = windSpeedKmh,
    )
}
