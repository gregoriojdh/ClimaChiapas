package com.gregorio.climachiapas.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "https://api.open-meteo.com/"

    // "by lazy": se crea solo la primera vez que se usa
    val service: OpenMeteoService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)                                   // dirección del servidor
            .addConverterFactory(GsonConverterFactory.create())  // JSON -> objetos Kotlin
            .build()
            .create(OpenMeteoService::class.java)
    }
}