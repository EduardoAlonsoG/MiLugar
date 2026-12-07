package com.escom.milugar.model

/**
 * Una reserva en Cloud Firestore, en la colección reservas/{folio} (D5.9).
 *
 * D5.5: valores predeterminados en todo y `var` en lugar de `val`, para que toObject() pueda
 * reconstruirla al leer.
 *
 * @property fecha día de la reserva con formato dd/MM/yyyy, como lo entrega FechaHoraActivity
 * @property horaInicio hora de entrada con formato «07 : 05» (D3.4)
 * @property estado por ahora siempre [ESTADO_ACTIVA]; nada la marca como concluida (deuda #5)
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
    }
}
