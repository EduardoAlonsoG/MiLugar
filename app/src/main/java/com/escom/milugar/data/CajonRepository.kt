package com.escom.milugar.data

import com.escom.milugar.model.Cajon
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Catálogo de cajones en Firestore: cajones/{clave} (Lote C.7, deuda #3).
 *
 * Las reglas dejan leerlos a cualquier cuenta con sesión y no dejan escribirlos. La única escritura
 * es la carga inicial, con la regla abierta un momento (DC.2).
 *
 * D5.7: llamadas asíncronas.
 */
object CajonRepository {

    private const val COLECCION_CAJONES = "cajones"
    private const val CAMPO_NIVEL = "nivel"
    private const val CAMPO_LOTE = "lote"

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    /**
     * Los cajones de un nivel, ordenados por clave. Se ordena aquí y no con orderBy para no
     * necesitar un índice compuesto (mismo criterio que el Lote 5.5).
     */
    fun delNivel(nivel: Int, alRecibir: (List<Cajon>) -> Unit, alFallar: (Exception) -> Unit) {
        db.collection(COLECCION_CAJONES)
            .whereEqualTo(CAMPO_NIVEL, nivel)
            .get()
            .addOnSuccessListener { resultado ->
                val cajones = resultado.documents.mapNotNull { it.toObject(Cajon::class.java) }
                alRecibir(cajones.sortedBy { it.clave })
            }
            .addOnFailureListener { error -> alFallar(error) }
    }

    /** Lote C.17 · Todos los cajones, para contar los libres de cada estacionamiento del mapa. */
    fun todos(alRecibir: (List<Cajon>) -> Unit, alFallar: (Exception) -> Unit) {
        db.collection(COLECCION_CAJONES)
            .get()
            .addOnSuccessListener { resultado ->
                alRecibir(resultado.documents.mapNotNull { it.toObject(Cajon::class.java) })
            }
            .addOnFailureListener { error -> alFallar(error) }
    }

    /** Lote C.17 · Los cajones de un estacionamiento (campo `lote`), ordenados por clave. */
    fun delLote(lote: String, alRecibir: (List<Cajon>) -> Unit, alFallar: (Exception) -> Unit) {
        db.collection(COLECCION_CAJONES)
            .whereEqualTo(CAMPO_LOTE, lote)
            .get()
            .addOnSuccessListener { resultado ->
                val cajones = resultado.documents.mapNotNull { it.toObject(Cajon::class.java) }
                alRecibir(cajones.sortedBy { it.clave })
            }
            .addOnFailureListener { error -> alFallar(error) }
    }
}
