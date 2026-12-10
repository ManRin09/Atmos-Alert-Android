package com.example.atmosalert.data.remote

interface WeatherApiService {
    suspend fun getCurrentWeather(
        latitude: Double,
        longitude: Double,
    ): WeatherDto
}
