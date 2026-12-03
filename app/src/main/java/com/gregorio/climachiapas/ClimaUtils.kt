package com.gregorio.climachiapas

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Funciones de ayuda: convierten los datos de la API en texto amigable
object ClimaUtils {

    private val espanol = Locale.forLanguageTag("es-MX")

    // Código WMO -> descripción en español
    fun descripcion(codigo: Int): String = when (codigo) {
        0 -> "Despejado"
        1 -> "Mayormente despejado"
        2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Niebla"
        in 51..57 -> "Llovizna"
        in 61..67 -> "Lluvia"
        in 71..77 -> "Nieve"
        in 80..82 -> "Chubascos"
        85, 86 -> "Nevadas"
        95 -> "Tormenta"
        96, 99 -> "Tormenta con granizo"
        else -> "Sin datos"
    }

    // Código WMO -> emoji
    fun emoji(codigo: Int): String = when (codigo) {
        0 -> "☀️"
        1 -> "🌤️"
        2 -> "⛅"
        3 -> "☁️"
        45, 48 -> "🌫️"
        in 51..57 -> "🌦️"
        in 61..67, in 80..82 -> "🌧️"
        in 71..77, 85, 86 -> "❄️"
        in 95..99 -> "⛈️"
        else -> "🌡️"
    }

    // "2026-12-05" -> "Hoy", "Mañana" o "Sábado 5"
    fun nombreDia(fechaIso: String, indice: Int): String {
        if (indice == 0) return "Hoy"
        if (indice == 1) return "Mañana"
        val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(fechaIso) ?: return fechaIso
        return SimpleDateFormat("EEEE d", espanol).format(fecha)
            .replaceFirstChar { it.uppercase() }
    }

    // Fecha de hoy: "Jueves, 3 de diciembre"
    fun fechaHoy(): String =
        SimpleDateFormat("EEEE, d 'de' MMMM", espanol).format(Date())
            .replaceFirstChar { it.uppercase() }
}