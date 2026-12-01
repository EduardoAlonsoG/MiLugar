package com.escom.milugar.util

import com.escom.milugar.R
import com.google.firebase.database.DatabaseException
import com.google.firebase.firestore.FirebaseFirestoreException

/**
 * Lote 5.6 · Con las reglas de seguridad aplicadas, una lectura sin permiso falla con un error de
 * permiso denegado. Esta función elige el mensaje que se le muestra al usuario, sin cerrar la app.
 *
 * @param mensajeGeneral el texto para cualquier otro error (sin red, servidor caído...)
 */
fun mensajeDeError(error: Exception, mensajeGeneral: Int): Int {
    val esPermisoDenegado =
        (error is FirebaseFirestoreException &&
            error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) ||
            (error is DatabaseException && error.message.orEmpty().contains(PERMISO_DENEGADO_RTDB, ignoreCase = true))
    return if (esPermisoDenegado) R.string.msg_permiso_denegado else mensajeGeneral
}

/** Texto con el que Realtime Database reporta el permiso denegado en el mensaje de la excepción. */
private const val PERMISO_DENEGADO_RTDB = "permission denied"
