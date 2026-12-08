package com.escom.milugar.data

import com.escom.milugar.model.GeometriaCampus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException

/**
 * TEMPORAL · Lote C.17. Agrega a cada cajón de Firestore el campo `lote` (DC.10).
 *
 * Reparto según lo dibujado en campus-escom-3d.svg:
 * - Oriente: A-01 a A-50.
 * - Sur: B-01 a B-34.
 * - Poniente 1: B-35 a B-42.
 * - Poniente 2: B-43 a B-50.
 *
 * Igual que la carga de los cajones del C.0: la regla de `cajones` se abre un momento con
 * `allow write: if request.auth != null;` y se regresa a `if false`. Este archivo, el elemento
 * «Asignar estacionamientos» del menú de la selección y sus cadenas se borran al terminar.
 */
object CargaLotes {

    private const val COLECCION_CAJONES = "cajones"
    private const val CAMPO_LOTE = "lote"
    private const val FIN_SUR = 34
    private const val FIN_PONIENTE_1 = 42

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    /** El estacionamiento de un cajón según su clave, o null si la clave no tiene el formato A-01. */
    private fun loteDe(clave: String): String? {
        val partes = clave.split("-")
        val numero = partes.getOrNull(1)?.toIntOrNull() ?: return null
        return when (partes[0]) {
            "A" -> GeometriaCampus.LOTE_ORIENTE
            "B" -> when {
                numero <= FIN_SUR -> GeometriaCampus.LOTE_SUR
                numero <= FIN_PONIENTE_1 -> GeometriaCampus.LOTE_PONIENTE_1
                else -> GeometriaCampus.LOTE_PONIENTE_2
            }
            else -> null
        }
    }

    /**
     * Lee los cajones y actualiza el campo `lote` de cada uno. D5.7: las respuestas llegan después
     * y todas al hilo principal, así que contarlas aquí es seguro.
     *
     * @param alTerminar cuántos se actualizaron, cuántos fallaron y si alguno falló por las reglas
     */
    fun asignar(alTerminar: (actualizados: Int, fallidos: Int, sinPermiso: Boolean) -> Unit) {
        CajonRepository.todos(
            alRecibir = { cajones ->
                val porAsignar = cajones.mapNotNull { cajon -> loteDe(cajon.clave)?.let { cajon.clave to it } }
                if (porAsignar.isEmpty()) {
                    alTerminar(0, 0, false)
                    return@todos
                }
                var actualizados = 0
                var fallidos = 0
                var sinPermiso = false
                for ((clave, lote) in porAsignar) {
                    db.collection(COLECCION_CAJONES).document(clave).update(CAMPO_LOTE, lote)
                        .addOnCompleteListener { tarea ->
                            if (tarea.isSuccessful) {
                                actualizados++
                            } else {
                                fallidos++
                                val error = tarea.exception
                                if (error is FirebaseFirestoreException &&
                                    error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                                ) {
                                    sinPermiso = true
                                }
                            }
                            if (actualizados + fallidos == porAsignar.size) {
                                alTerminar(actualizados, fallidos, sinPermiso)
                            }
                        }
                }
            },
            alFallar = { error ->
                val denegado = error is FirebaseFirestoreException &&
                    error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                alTerminar(0, 1, denegado)
            }
        )
    }
}
