package com.gregorio.climachiapas

import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.gregorio.climachiapas.api.RetrofitClient
import com.gregorio.climachiapas.api.WeatherResponse
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    // Vistas de la pantalla
    private lateinit var actvCiudad: MaterialAutoCompleteTextView
    private lateinit var tvFecha: TextView
    private lateinit var tvCiudad: TextView
    private lateinit var tvTemperatura: TextView
    private lateinit var tvDescripcion: TextView
    private lateinit var tvEmoji: TextView
    private lateinit var tvHumedad: TextView
    private lateinit var tvViento: TextView
    private lateinit var tvActualizado: TextView
    private lateinit var pbCargando: ProgressBar
    private lateinit var rvPronostico: RecyclerView
    private lateinit var btnModo: ImageButton

    // Ajustes guardados en el teléfono (modo y ciudad elegida)
    private val preferencias by lazy { getSharedPreferences("ajustes", MODE_PRIVATE) }

    private val adaptador = PronosticoAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Aplica el modo guardado (día, noche o el del sistema)
        AppCompatDelegate.setDefaultNightMode(
            preferencias.getInt("modo", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        )
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Margen propio de 20dp + barras del sistema
        val margen = (20 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left + margen,
                systemBars.top + margen,
                systemBars.right + margen,
                systemBars.bottom + margen
            )
            insets
        }

        enlazarVistas()
        configurarLista()
        configurarSelector()
        configurarModo()
        tvFecha.text = ClimaUtils.fechaHoy()

        // Carga la última ciudad elegida (la primera vez: Tuxtla)
        val indiceGuardado = preferencias.getInt("ciudad", 0)
        cargarClima(CIUDADES_CHIAPAS[indiceGuardado])
    }

    // Conecta cada variable con su vista del XML
    private fun enlazarVistas() {
        actvCiudad = findViewById(R.id.actvCiudad)
        tvFecha = findViewById(R.id.tvFecha)
        tvCiudad = findViewById(R.id.tvCiudad)
        tvTemperatura = findViewById(R.id.tvTemperatura)
        tvDescripcion = findViewById(R.id.tvDescripcion)
        tvEmoji = findViewById(R.id.tvEmoji)
        tvHumedad = findViewById(R.id.tvHumedad)
        tvViento = findViewById(R.id.tvViento)
        tvActualizado = findViewById(R.id.tvActualizado)
        pbCargando = findViewById(R.id.pbCargando)
        rvPronostico = findViewById(R.id.rvPronostico)
        btnModo = findViewById(R.id.btnModo)
    }

    // RecyclerView: lista vertical con líneas divisorias
    private fun configurarLista() {
        rvPronostico.layoutManager = LinearLayoutManager(this)
        rvPronostico.adapter = adaptador
        rvPronostico.addItemDecoration(
            DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        )
    }

    // Selector de ciudades
    private fun configurarSelector() {
        val nombres = CIUDADES_CHIAPAS.map { it.nombre }
        val adaptadorCiudades = ArrayAdapter(this, android.R.layout.simple_list_item_1, nombres)
        actvCiudad.setAdapter(adaptadorCiudades)

        // Muestra la ciudad guardada en el selector
        val indiceGuardado = preferencias.getInt("ciudad", 0)
        actvCiudad.setText(nombres[indiceGuardado], false)

        // Cuando el usuario elige una ciudad: se guarda y se consulta la API
        actvCiudad.setOnItemClickListener { _, _, posicion, _ ->
            preferencias.edit().putInt("ciudad", posicion).apply()
            cargarClima(CIUDADES_CHIAPAS[posicion])
        }
    }

    // Botón modo día / noche
    private fun configurarModo() {
        val modoNocheActivo = (resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        // En modo noche se muestra el sol (para cambiar a día) y viceversa
        btnModo.setImageResource(
            if (modoNocheActivo) R.drawable.ic_modo_dia else R.drawable.ic_modo_noche
        )

        btnModo.setOnClickListener {
            val nuevoModo = if (modoNocheActivo) AppCompatDelegate.MODE_NIGHT_NO
            else AppCompatDelegate.MODE_NIGHT_YES
            preferencias.edit().putInt("modo", nuevoModo).apply()   // se recuerda al cerrar la app
            AppCompatDelegate.setDefaultNightMode(nuevoModo)        // aplica el cambio
        }
    }

    // ===== Consumo de la API =====
    private fun cargarClima(ciudad: Ciudad) {
        lifecycleScope.launch {
            mostrarCargando(true)
            tvCiudad.text = ciudad.nombre
            try {
                val respuesta = RetrofitClient.service.getForecast(ciudad.latitud, ciudad.longitud)
                mostrarClimaActual(respuesta)
                mostrarPronostico(respuesta)
                Log.d("ClimaAPI", "Datos cargados para ${ciudad.nombre}")
            } catch (e: Exception) {
                Log.e("ClimaAPI", "Error al consumir la API: ${e.message}")
                tvDescripcion.text = "Sin conexión"
                tvEmoji.text = "📡"
                Toast.makeText(
                    this@MainActivity,
                    "No se pudo obtener el clima. Revisa tu conexión a internet.",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                mostrarCargando(false)
            }
        }
    }

    // Llena la parte de arriba (clima actual)
    private fun mostrarClimaActual(respuesta: WeatherResponse) {
        val actual = respuesta.current
        tvTemperatura.text = "${actual.temperature.roundToInt()}°C"
        tvDescripcion.text = ClimaUtils.descripcion(actual.weatherCode)
        tvEmoji.text = ClimaUtils.emoji(actual.weatherCode)
        tvHumedad.text = "${actual.humidity}%"
        tvViento.text = "${actual.windSpeed} km/h"

        // "2026-12-03T08:15" -> "08:15"
        val hora = actual.time.substringAfter("T")
        tvActualizado.text = "Actualizado a las $hora · Datos: Open-Meteo.com"
    }

    // Convierte las listas de "daily" en una lista de días para el RecyclerView
    private fun mostrarPronostico(respuesta: WeatherResponse) {
        val d = respuesta.daily
        val dias = d.time.indices.map { i ->
            DiaPronostico(
                fecha = d.time[i],
                max = d.tempMax[i],
                min = d.tempMin[i],
                codigo = d.weatherCode[i]
            )
        }
        adaptador.actualizar(dias)
    }

    private fun mostrarCargando(cargando: Boolean) {
        pbCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        actvCiudad.isEnabled = !cargando
    }
}