package com.escom.milugar.model

/**
 * La calificación del servicio de una cuenta, en Firestore: calificaciones/{uid} (Lote C.13).
 * Una por cuenta: volver a calificar la reemplaza. D5.5: `var` y valores predeterminados.
 *
 * @property estrellas de 0.5 a 5, en pasos de media estrella, como el RatingBar del Lote 3.5
 * @property fecha milisegundos desde 1970 de la última vez que se guardó
 */
data class Calificacion(
    var uid: String = "",
    var estrellas: Double = 0.0,
    var comentario: String = "",
    var fecha: Long = 0L
)
