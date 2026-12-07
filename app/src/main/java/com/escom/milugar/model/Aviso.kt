package com.escom.milugar.model

import com.google.firebase.firestore.DocumentId

/**
 * Un aviso del historial de Notificaciones, en Firestore: avisos/{id} (Lote C.11).
 *
 * No guarda texto para el usuario: la pantalla lo arma desde strings.xml según el [tipo] (D0.3).
 * D5.5: `var` y valores predeterminados.
 *
 * @property id lo asigna Firestore; @DocumentId lo llena al leer y no se escribe como campo
 * @property creado milisegundos desde 1970, para ordenar del más reciente al más antiguo
 */
data class Aviso(
    @DocumentId var id: String = "",
    var uid: String = "",
    var tipo: String = "",
    var folio: String = "",
    var cajon: String = "",
    var fecha: String = "",
    var horaInicio: String = "",
    var creado: Long = 0L
) {
    companion object {
        /** Valores guardados en Firestore, no texto de la interfaz. */
        const val TIPO_RESERVA_CONFIRMADA = "reserva_confirmada"
        const val TIPO_RESERVA_CANCELADA = "reserva_cancelada"
    }
}
