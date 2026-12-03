package com.gregorio.climachiapas.api

import com.google.gson.annotations.SerializedName

// Respuesta completa de la API (el JSON entero)
data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val current: CurrentWeather,   // bloque "current"
    val daily: DailyForecast       // bloque "daily"
)

// Clima actual
data class CurrentWeather(
    val time: String,
    @SerializedName("temperature_2m") val temperature: Double,
    @SerializedName("relative_humidity_2m") val humidity: Int,
    @SerializedName("weather_code") val weatherCode: Int,
    @SerializedName("wind_speed_10m") val windSpeed: Double
)

// Pronóstico de 7 días (listas: posición 0 = hoy, 1 = mañana...)
data class DailyForecast(
    val time: List<String>,
    @SerializedName("temperature_2m_max") val tempMax: List<Double>,
    @SerializedName("temperature_2m_min") val tempMin: List<Double>,
    @SerializedName("weather_code") val weatherCode: List<Int>
)