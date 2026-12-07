package com.escom.milugar.data

import com.escom.milugar.model.Aviso
import com.escom.milugar.model.Reserva
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Historial de avisos en Firestore: avisos/{id}. Cada cuenta sólo lee y crea los suyos.
 *
 * D5.7: llamadas asíncronas. Lotes que la usan: C.9 y C.10 (registrar), C.11 (pantalla).
 */
object AvisoRepository {

    private const val COLECCION_AVISOS = "avisos"
    private const val CAMPO_UID = "uid"

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    /** Registra un aviso con id automático. Si falla, la reserva no se ve afectada. */
    fun registrar(aviso: Aviso, alTerminar: (Boolean) -> Unit) {
        db.collection(COLECCION_AVISOS).add(aviso)
            .addOnSuccessListener { alTerminar(true) }
            .addOnFailureListener { alTerminar(false) }
    }

    /**
     * Lotes C.9 y C.10 · Deja en el historial que una reserva se confirmó o se canceló. Si no se
     * guarda, la reserva ya cambió, así que no se avisa ni se reintenta.
     *
     * @param tipo [Aviso.TIPO_RESERVA_CONFIRMADA] o [Aviso.TIPO_RESERVA_CANCELADA]
     */
    fun registrarDeReserva(reserva: Reserva, tipo: String) {
        val aviso = Aviso(
            uid = reserva.uid,
            tipo = tipo,
            folio = reserva.folio,
            cajon = reserva.cajon,
            fecha = reserva.fecha,
            horaInicio = reserva.horaInicio,
            creado = System.currentTimeMillis()
        )
        registrar(aviso) { }
    }

    /**
     * Los avisos de la cuenta, del más reciente al más antiguo. Se ordenan aquí y no con orderBy,
     * para no necesitar un índice compuesto (mismo criterio que el Lote 5.5).
     */
    fun misAvisos(uid: String, alRecibir: (List<Aviso>) -> Unit, alFallar: (Exception) -> Unit) {
        db.collection(COLECCION_AVISOS)
            .whereEqualTo(CAMPO_UID, uid)
            .get()
            .addOnSuccessListener { resultado ->
                val avisos = resultado.documents.mapNotNull { it.toObject(Aviso::class.java) }
                alRecibir(avisos.sortedByDescending { it.creado })
            }
            .addOnFailureListener { error -> alFallar(error) }
    }
}
