package com.gregorio.climachiapas

// Una ciudad con sus coordenadas (lo que pide la API)
data class Ciudad(
    val nombre: String,
    val latitud: Double,
    val longitud: Double
)

// Lista de ciudades disponibles en el selector
val CIUDADES_CHIAPAS = listOf(
    Ciudad("Tuxtla Gutiérrez", 16.75, -93.12),
    Ciudad("San Cristóbal de las Casas", 16.74, -92.64),
    Ciudad("Tapachula", 14.90, -92.26),
    Ciudad("Comitán de Domínguez", 16.25, -92.13),
    Ciudad("Palenque", 17.51, -91.98),
    Ciudad("Chiapa de Corzo", 16.71, -93.01),
    Ciudad("Ocosingo", 16.91, -92.10),
    Ciudad("Tonalá", 16.09, -93.75)
)