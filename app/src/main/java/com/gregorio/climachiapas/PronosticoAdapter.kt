package com.gregorio.climachiapas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.roundToInt

// Datos de un solo día del pronóstico
data class DiaPronostico(
    val fecha: String,
    val max: Double,
    val min: Double,
    val codigo: Int
)

class PronosticoAdapter : RecyclerView.Adapter<PronosticoAdapter.DiaViewHolder>() {

    private var dias: List<DiaPronostico> = emptyList()

    // Guarda las referencias a las vistas de item_dia.xml
    class DiaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDia: TextView = view.findViewById(R.id.tvDia)
        val tvDescDia: TextView = view.findViewById(R.id.tvDescDia)
        val tvEmojiDia: TextView = view.findViewById(R.id.tvEmojiDia)
        val tvMax: TextView = view.findViewById(R.id.tvMax)
        val tvMin: TextView = view.findViewById(R.id.tvMin)
    }

    // Crea una fila usando el molde item_dia.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DiaViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dia, parent, false)
        return DiaViewHolder(vista)
    }

    // Llena la fila con los datos del día correspondiente
    override fun onBindViewHolder(holder: DiaViewHolder, position: Int) {
        val dia = dias[position]
        holder.tvDia.text = ClimaUtils.nombreDia(dia.fecha, position)
        holder.tvDescDia.text = ClimaUtils.descripcion(dia.codigo)
        holder.tvEmojiDia.text = ClimaUtils.emoji(dia.codigo)
        holder.tvMax.text = "${dia.max.roundToInt()}°"
        holder.tvMin.text = "${dia.min.roundToInt()}°"
    }

    override fun getItemCount(): Int = dias.size

    // Recibe los nuevos días y refresca la lista
    fun actualizar(nuevosDias: List<DiaPronostico>) {
        dias = nuevosDias
        notifyDataSetChanged()
    }
}