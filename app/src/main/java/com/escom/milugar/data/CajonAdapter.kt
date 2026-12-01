package com.escom.milugar.data

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.escom.milugar.R
import com.escom.milugar.databinding.CardLayoutBinding
import com.escom.milugar.model.Cajon

/**
 * Lote 4.3 · Adaptador de la lista de cajones.
 *
 * No conoce ninguna Activity: quien lo crea decide qué pasa al tocar una tarjeta con [alTocar].
 * Recibe la lista visible (la que filtra el SearchView del Lote 4.4); cuando cambia, quien la
 * tiene llama a notifyDataSetChanged() (D4.10).
 */
class CajonAdapter(
    private val cajones: List<Cajon>,
    private val alTocar: (Cajon) -> Unit
) : RecyclerView.Adapter<CajonAdapter.CajonViewHolder>() {

    /** Guarda las referencias a las cuatro vistas de la tarjeta para no buscarlas cada vez. */
    inner class CajonViewHolder(binding: CardLayoutBinding) : RecyclerView.ViewHolder(binding.root) {
        val ivCajon = binding.ivCajon
        val tvClave = binding.tvClave
        val tvUbicacion = binding.tvUbicacion
        val tvEstado = binding.tvEstado
    }

    override fun getItemCount(): Int = cajones.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CajonViewHolder {
        val binding = CardLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CajonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CajonViewHolder, position: Int) {
        val cajon = cajones[position]
        val contexto = holder.itemView.context

        holder.tvClave.text = cajon.clave
        holder.tvUbicacion.text =
            contexto.getString(R.string.formato_ubicacion, cajon.nivel, cajon.zona)

        // Libre u ocupado: texto y fondo desde recursos
        if (cajon.disponible) {
            holder.tvEstado.setText(R.string.estado_libre)
            holder.tvEstado.setBackgroundResource(R.drawable.bg_chip_libre)
        } else {
            holder.tvEstado.setText(R.string.estado_ocupado)
            holder.tvEstado.setBackgroundResource(R.drawable.bg_chip_ocupado)
        }
        // Un cajón ocupado se ve atenuado, pero se puede tocar: la pantalla avisa que está apartado
        holder.ivCajon.alpha = if (cajon.disponible) OPACO else ATENUADO

        holder.itemView.setOnClickListener { alTocar(cajon) }
    }

    companion object {
        private const val OPACO = 1f
        private const val ATENUADO = 0.4f
    }
}
