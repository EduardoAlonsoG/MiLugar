package com.escom.milugar.data

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.recyclerview.widget.RecyclerView
import com.escom.milugar.R
import com.escom.milugar.databinding.CardReservaBinding
import com.escom.milugar.model.Reserva

/**
 * Lote 5.5 · Adaptador de la pestaña Mis reservas. Igual que CajonAdapter, no conoce ninguna
 * Activity. Recibe la lista que llena MisReservasFragment con la respuesta de Firestore.
 *
 * Lote C.10: muestra el estado calculado (DC.8) y avisa qué tarjeta se tocó con [alTocar].
 */
class ReservaAdapter(
    private val reservas: List<Reserva>,
    private val alTocar: (Reserva) -> Unit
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

        // Lote C.10: el estado se calcula con la hora del teléfono; texto y color salen de recursos
        when (reserva.estadoAl(System.currentTimeMillis())) {
            Reserva.ESTADO_CANCELADA -> mostrarEstado(holder, R.string.estado_cancelada, R.drawable.bg_chip_ocupado)
            Reserva.ESTADO_EN_CURSO -> mostrarEstado(holder, R.string.estado_en_curso, R.drawable.bg_chip_en_curso)
            Reserva.ESTADO_CONCLUIDA -> mostrarEstado(holder, R.string.estado_concluida, R.drawable.bg_chip_concluida)
            else -> mostrarEstado(holder, R.string.estado_activa, R.drawable.bg_chip_libre)
        }

        holder.itemView.setOnClickListener { alTocar(reserva) }
    }

    private fun mostrarEstado(holder: ReservaViewHolder, @StringRes texto: Int, @DrawableRes fondo: Int) {
        holder.tvEstado.setText(texto)
        holder.tvEstado.setBackgroundResource(fondo)
    }
}
