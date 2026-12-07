package com.escom.milugar.data

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.escom.milugar.R
import com.escom.milugar.databinding.CardAvisoBinding
import com.escom.milugar.model.Aviso
import java.util.Calendar

/**
 * Lote C.11 · Adaptador del historial de NotificacionesActivity. El aviso no guarda texto: título,
 * detalle e icono se arman aquí desde recursos según el tipo (D0.3).
 */
class AvisoAdapter(
    private val avisos: List<Aviso>
) : RecyclerView.Adapter<AvisoAdapter.AvisoViewHolder>() {

    /** Guarda las referencias a las vistas de la tarjeta. */
    inner class AvisoViewHolder(binding: CardAvisoBinding) : RecyclerView.ViewHolder(binding.root) {
        val ivAviso = binding.ivAviso
        val tvTitulo = binding.tvTituloAviso
        val tvDetalle = binding.tvDetalleAviso
        val tvFecha = binding.tvFechaAviso
    }

    override fun getItemCount(): Int = avisos.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AvisoViewHolder {
        val binding = CardAvisoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AvisoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AvisoViewHolder, position: Int) {
        val aviso = avisos[position]
        val contexto = holder.itemView.context

        // Las tarjetas se reciclan: el icono y su tinte se ponen en los dos casos
        if (aviso.tipo == Aviso.TIPO_RESERVA_CANCELADA) {
            holder.ivAviso.setImageResource(R.drawable.ic_reservaciones)
            holder.ivAviso.imageTintList = ContextCompat.getColorStateList(contexto, R.color.ocupado)
            holder.tvTitulo.setText(R.string.aviso_reserva_cancelada)
        } else {
            holder.ivAviso.setImageResource(R.drawable.ic_confirmado) // Ya es verde
            holder.ivAviso.imageTintList = null
            holder.tvTitulo.setText(R.string.aviso_reserva_confirmada)
        }

        holder.tvDetalle.text = contexto.getString(
            R.string.formato_detalle_aviso, aviso.cajon, aviso.fecha, aviso.horaInicio, aviso.folio
        )

        // Cuándo se registró, con los mismos formatos de fecha y hora de FechaHoraActivity
        val cuando = Calendar.getInstance()
        cuando.timeInMillis = aviso.creado
        val fecha = contexto.getString(
            R.string.formato_fecha,
            cuando.get(Calendar.DAY_OF_MONTH),
            cuando.get(Calendar.MONTH) + 1, // D3.3: en Calendar los meses empiezan en 0
            cuando.get(Calendar.YEAR)
        )
        val hora = contexto.getString(
            R.string.formato_hora, cuando.get(Calendar.HOUR_OF_DAY), cuando.get(Calendar.MINUTE)
        )
        holder.tvFecha.text = contexto.getString(R.string.formato_fecha_aviso, fecha, hora)
    }
}
