package com.escom.milugar.data

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.escom.milugar.R
import com.escom.milugar.databinding.CardVehiculoBinding
import com.escom.milugar.model.Vehiculo

/**
 * Lote C.4 · Adaptador de la lista de VehiculosActivity. Igual que CajonAdapter y ReservaAdapter,
 * no conoce ninguna Activity: avisa con [alTocar] (marcar como principal) y [alEliminar].
 */
class VehiculoAdapter(
    private val vehiculos: List<Vehiculo>,
    private val alTocar: (Vehiculo) -> Unit,
    private val alEliminar: (Vehiculo) -> Unit
) : RecyclerView.Adapter<VehiculoAdapter.VehiculoViewHolder>() {

    /** Guarda las referencias a las vistas de la tarjeta. */
    inner class VehiculoViewHolder(binding: CardVehiculoBinding) : RecyclerView.ViewHolder(binding.root) {
        val tvModelo = binding.tvModelo
        val tvPlacas = binding.tvPlacas
        val tvColor = binding.tvColor
        val tvPrincipal = binding.tvPrincipal
        val btnEliminar = binding.btnEliminarVehiculo
    }

    override fun getItemCount(): Int = vehiculos.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VehiculoViewHolder {
        val binding = CardVehiculoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VehiculoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VehiculoViewHolder, position: Int) {
        val vehiculo = vehiculos[position]
        val contexto = holder.itemView.context

        holder.tvModelo.text = vehiculo.modelo
        holder.tvPlacas.text = contexto.getString(R.string.formato_placas, vehiculo.placa)
        holder.tvColor.text = contexto.getString(R.string.formato_color, vehiculo.color)
        // Las tarjetas se reciclan: hay que poner la visibilidad en los dos casos
        holder.tvPrincipal.visibility = if (vehiculo.principal) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener { alTocar(vehiculo) }
        holder.btnEliminar.setOnClickListener { alEliminar(vehiculo) }
    }
}
