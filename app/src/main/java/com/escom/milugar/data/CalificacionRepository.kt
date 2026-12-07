package com.escom.milugar.data

import com.escom.milugar.model.Calificacion
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Calificaciones del servicio en Firestore: calificaciones/{uid}, una por cuenta.
 *
 * D5.7: llamadas asíncronas. Lote que la usa: C.13.
 */
object CalificacionRepository {

    private const val COLECCION_CALIFICACIONES = "calificaciones"

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    /** Guarda o reemplaza la calificación de la cuenta; el UID es el id del documento. */
    fun guardar(calificacion: Calificacion, alTerminar: (Boolean) -> Unit) {
        db.collection(COLECCION_CALIFICACIONES).document(calificacion.uid).set(calificacion)
            .addOnSuccessListener { alTerminar(true) }
            .addOnFailureListener { alTerminar(false) }
    }

    /** La calificación anterior de la cuenta, o null si nunca ha calificado. */
    fun leer(uid: String, alRecibir: (Calificacion?) -> Unit, alFallar: (Exception) -> Unit) {
        db.collection(COLECCION_CALIFICACIONES).document(uid).get()
            .addOnSuccessListener { documento -> alRecibir(documento.toObject(Calificacion::class.java)) }
            .addOnFailureListener { error -> alFallar(error) }
    }
}
