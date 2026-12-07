package com.escom.milugar.model

/**
 * Lo apartado de un cajón en un día, en Firestore: ocupaciones/{clave}_{yyyyMMdd} (DC.6).
 *
 * Saber si un cajón está libre en un horario es leer este documento y revisar si algún bloque se
 * cruza con ese horario. D5.5: `var` y valores predeterminados.
 *
 * @property fecha con formato dd/MM/yyyy, igual que en Reserva, para poder consultar por día
 */
data class Ocupacion(
    var cajon: String = "",
    var fecha: String = "",
    var bloques: List<Bloque> = emptyList()
) {
    /** true si ningún bloque del día se cruza con el horario [inicio, fin), en minutos. */
    fun estaLibre(inicio: Int, fin: Int): Boolean = bloques.none { it.seCruzaCon(inicio, fin) }

    companion object {
        private const val MINUTOS_POR_HORA = 60

        /**
         * Convierte la hora como la muestra la app, «07 : 05» (D3.4), a minutos desde la
         * medianoche. Devuelve -1 si el texto no tiene ese formato.
         */
        fun minutosDe(hora: String): Int {
            val partes = hora.split(":").map { it.trim() }
            if (partes.size != 2) return -1
            val h = partes[0].toIntOrNull() ?: return -1
            val m = partes[1].toIntOrNull() ?: return -1
            return h * MINUTOS_POR_HORA + m
        }

        /** Minuto de salida: la entrada más las horas reservadas. Puede pasar de 1440 (DC.7). */
        fun finDe(inicio: Int, horas: Int): Int = inicio + horas * MINUTOS_POR_HORA
    }
}

/**
 * Un horario apartado dentro de una ocupación. No guarda el UID: cualquier cuenta con sesión puede
 * leer las ocupaciones (DC.6). El folio basta para quitarlo al cancelar (Lote C.10).
 *
 * @property inicio minuto de entrada desde la medianoche
 * @property fin minuto de salida; el bloque ocupa [inicio, fin)
 */
data class Bloque(
    var folio: String = "",
    var inicio: Int = 0,
    var fin: Int = 0
) {
    /** Dos horarios se cruzan si uno empieza antes de que el otro termine, y al revés. */
    fun seCruzaCon(otroInicio: Int, otroFin: Int): Boolean = otroInicio < fin && otroFin > inicio
}
