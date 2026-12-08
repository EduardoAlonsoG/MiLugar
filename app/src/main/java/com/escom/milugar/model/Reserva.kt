package com.escom.milugar.model

import java.util.Calendar

/**
 * Una reserva en Cloud Firestore, en la colección reservas/{folio} (D5.9).
 *
 * D5.5: valores predeterminados en todo y `var` en lugar de `val`, para que toObject() pueda
 * reconstruirla al leer.
 *
 * @property fecha día de la reserva con formato dd/MM/yyyy, como lo entrega FechaHoraActivity
 * @property horaInicio hora de entrada con formato «07 : 05» (D3.4)
 * @property estado sólo [ESTADO_ACTIVA] o [ESTADO_CANCELADA]; los demás se calculan con [estadoAl]
 */
data class Reserva(
    var folio: String = "",
    var uid: String = "",
    var cajon: String = "",
    var nivel: Int = 0,
    var fecha: String = "",
    var horaInicio: String = "",
    var horas: Int = 0,
    var placa: String = "",
    var estado: String = ""
) {
    companion object {
        /** Valor guardado en Firestore, no texto de la interfaz: en pantalla se usa R.string.estado_activa. */
        const val ESTADO_ACTIVA = "activa"

        /**
         * Lote C.10. Sólo se guardan «activa» y «cancelada»; «En curso» y «Concluida» se calculan
         * al mostrar la reserva (DC.8).
         */
        const val ESTADO_CANCELADA = "cancelada"

        /** Lote C.10 · Calculados, nunca guardados (DC.8). */
        const val ESTADO_EN_CURSO = "en_curso"
        const val ESTADO_CONCLUIDA = "concluida"

        /**
         * Orden de «Mis reservas» por el color del estado: En curso (azul), Activa (verde),
         * Cancelada (rojo) y Concluida (gris). Lo pidió el equipo después del Lote C.17.
         */
        private val ORDEN_ESTADOS = listOf(ESTADO_EN_CURSO, ESTADO_ACTIVA, ESTADO_CANCELADA, ESTADO_CONCLUIDA)

        /** Posición de un estado en ORDEN_ESTADOS; uno desconocido va al final. */
        fun ordenDe(estado: String): Int {
            val posicion = ORDEN_ESTADOS.indexOf(estado)
            return if (posicion >= 0) posicion else ORDEN_ESTADOS.size
        }

        private const val MILIS_POR_MINUTO = 60_000L
    }

    /**
     * Lote C.10 · El estado que se muestra (DC.8): Cancelada si así se guardó; si no, Activa antes
     * de la hora de entrada, En curso entre la entrada y la salida, y Concluida después.
     *
     * Tiene un parámetro a propósito: Firestore sólo toma como campos las funciones get…() sin
     * parámetros, así que ésta no se guarda en el documento.
     *
     * @param ahora milisegundos desde 1970, normalmente System.currentTimeMillis()
     */
    fun estadoAl(ahora: Long): String {
        if (estado == ESTADO_CANCELADA) return ESTADO_CANCELADA
        val entrada = entradaEnMilis() ?: return ESTADO_ACTIVA // Fecha ilegible: se deja como se guardó
        val salida = entrada + horas * 60 * MILIS_POR_MINUTO
        return when {
            ahora < entrada -> ESTADO_ACTIVA
            ahora < salida -> ESTADO_EN_CURSO
            else -> ESTADO_CONCLUIDA
        }
    }

    /** dd/MM/yyyy y «07 : 05» → milisegundos, con la zona horaria del teléfono; null si no se entiende. */
    private fun entradaEnMilis(): Long? {
        val partes = fecha.split("/")
        if (partes.size != 3) return null
        val dia = partes[0].toIntOrNull() ?: return null
        val mes = partes[1].toIntOrNull() ?: return null
        val anio = partes[2].toIntOrNull() ?: return null
        val minutos = Ocupacion.minutosDe(horaInicio)
        if (minutos < 0) return null

        val calendario = Calendar.getInstance()
        calendario.clear()
        calendario.set(anio, mes - 1, dia) // D3.3: en Calendar los meses empiezan en 0
        return calendario.timeInMillis + minutos * MILIS_POR_MINUTO
    }
}
