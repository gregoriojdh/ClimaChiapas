package com.gregorio.climachiapas.api

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoService {

    // Arma la URL: https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&...
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m",
        @Query("daily") daily: String = "temperature_2m_max,temperature_2m_min,weather_code",
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse
}