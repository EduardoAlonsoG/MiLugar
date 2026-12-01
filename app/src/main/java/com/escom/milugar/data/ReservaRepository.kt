package com.escom.milugar.data

import com.escom.milugar.model.Reserva
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Reservas en Cloud Firestore, colección reservas.
 *
 * D5.7: las llamadas son asíncronas; el resultado llega a la función que se pasa como parámetro.
 */
object ReservaRepository {

    private const val COLECCION_RESERVAS = "reservas"
    private const val CAMPO_UID = "uid"

    private val db = FirebaseFirestore.getInstance()

    /**
     * Lote 5.4 · D5.9: el documento se llama igual que el folio, que ya aparece en la confirmación
     * y en la notificación. Con add() el identificador lo inventaría Firestore.
     */
    fun guardar(reserva: Reserva, alTerminar: (Boolean) -> Unit) {
        db.collection(COLECCION_RESERVAS).document(reserva.folio).set(reserva)
            .addOnSuccessListener { alTerminar(true) }
            .addOnFailureListener { alTerminar(false) }
    }

    /**
     * Lote 5.5 · Las reservas de una cuenta, de la fecha más reciente a la más antigua.
     *
     * El orden se hace aquí y no con orderBy("fecha") en la consulta, por dos razones: whereEqualTo
     * sobre uid más orderBy sobre fecha obliga a crear un índice compuesto en la consola, y la
     * fecha se guarda como texto dd/MM/yyyy, que ordenado como texto queda mal (el día va primero).
     */
    fun misReservas(uid: String, alRecibir: (List<Reserva>) -> Unit, alFallar: (Exception) -> Unit) {
        db.collection(COLECCION_RESERVAS)
            .whereEqualTo(CAMPO_UID, uid)
            .get()
            .addOnSuccessListener { resultado ->
                val reservas = resultado.documents.mapNotNull { it.toObject(Reserva::class.java) }
                alRecibir(reservas.sortedByDescending { claveDeOrden(it.fecha) })
            }
            .addOnFailureListener { error -> alFallar(error) }
    }

    /** dd/MM/yyyy → yyyyMMdd, que sí se ordena bien como texto. */
    private fun claveDeOrden(fecha: String): String {
        val partes = fecha.split("/")
        return if (partes.size == 3) partes[2] + partes[1] + partes[0] else fecha
    }
}
