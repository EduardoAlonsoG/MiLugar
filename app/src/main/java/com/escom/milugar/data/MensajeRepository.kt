package com.escom.milugar.data

import com.escom.milugar.model.Mensaje
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Mensajes de Contáctanos en Firestore: mensajes/{id}. La app sólo los crea; las reglas no dejan
 * leerlos desde la app y el equipo los revisa en la consola. No se envía ningún correo.
 *
 * D5.7: llamada asíncrona. Lote que la usa: C.12.
 */
object MensajeRepository {

    private const val COLECCION_MENSAJES = "mensajes"

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    fun enviar(mensaje: Mensaje, alTerminar: (Boolean) -> Unit) {
        db.collection(COLECCION_MENSAJES).add(mensaje)
            .addOnSuccessListener { alTerminar(true) }
            .addOnFailureListener { alTerminar(false) }
    }
}
