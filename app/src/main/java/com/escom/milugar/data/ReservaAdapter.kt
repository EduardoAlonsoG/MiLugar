package com.escom.milugar.data

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.escom.milugar.R
import com.escom.milugar.databinding.CardReservaBinding
import com.escom.milugar.model.Reserva

/**
 * Lote 5.5 · Adaptador de la pestaña Mis reservas. Igual que CajonAdapter, no conoce ninguna
 * Activity. Recibe la lista que llena MisReservasFragment con la respuesta de Firestore.
 */
class ReservaAdapter(
    private val reservas: List<Reserva>
) : RecyclerView.Adapter<ReservaAdapter.ReservaViewHolder>() {

    /** Guarda las referencias a las vistas de la tarjeta. */
    inner class ReservaViewHolder(binding: CardReservaBinding) : RecyclerView.ViewHolder(binding.root) {
        val tvCajon = binding.tvCajonReserva
        val tvHorario = binding.tvHorarioReserva
        val tvFolio = binding.tvFolioReserva
        val tvEstado = binding.tvEstadoReserva
    }

    override fun getItemCount(): Int = reservas.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReservaViewHolder {
        val binding = CardReservaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReservaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReservaViewHolder, position: Int) {
        val reserva = reservas[position]
        val contexto = holder.itemView.context

        holder.tvCajon.text = contexto.getString(R.string.formato_reserva_cajon, reserva.cajon, reserva.nivel)
        val duracion = contexto.resources.getQuantityString(R.plurals.duracion_horas, reserva.horas, reserva.horas)
        holder.tvHorario.text = contexto.getString(
            R.string.formato_fecha_hora_elegida, reserva.fecha, reserva.horaInicio, duracion
        )
        holder.tvFolio.text = reserva.folio
        // Por ahora toda reserva queda activa (deuda #5): el valor guardado se traduce a texto de recursos
        holder.tvEstado.setText(R.string.estado_activa)
    }
}
