package com.escom.milugar.data

import com.escom.milugar.model.Ocupacion
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Ocupaciones de los cajones en Firestore: ocupaciones/{clave}_{yyyyMMdd} (DC.6).
 *
 * Cualquier cuenta con sesión las lee, porque para saber si un cajón está libre hay que ver lo
 * apartado por los demás; por eso los bloques no guardan el UID.
 *
 * D5.7: llamadas asíncronas. Lotes que la usan: C.8 (lectura), C.9 y C.10 (transacciones, que se
 * agregan en esos lotes), C.14 (mapa).
 */
object OcupacionRepository {

    const val COLECCION_OCUPACIONES = "ocupaciones"
    private const val CAMPO_FECHA = "fecha"

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    /** Id del documento: la clave del cajón y el día como yyyyMMdd, por ejemplo «A-02_20261208». */
    fun idDe(cajon: String, fecha: String): String = cajon + "_" + diaDe(fecha)

    /** dd/MM/yyyy → yyyyMMdd. Si la fecha no tiene ese formato, se usa tal cual sin diagonales. */
    fun diaDe(fecha: String): String {
        val partes = fecha.split("/")
        return if (partes.size == 3) partes[2] + partes[1] + partes[0] else fecha.replace("/", "")
    }

    /** Lote C.8 · Todas las ocupaciones de un día, para marcar qué cajones están ocupados. */
    fun delDia(fecha: String, alRecibir: (List<Ocupacion>) -> Unit, alFallar: (Exception) -> Unit) {
        db.collection(COLECCION_OCUPACIONES)
            .whereEqualTo(CAMPO_FECHA, fecha)
            .get()
            .addOnSuccessListener { resultado ->
                alRecibir(resultado.documents.mapNotNull { it.toObject(Ocupacion::class.java) })
            }
            .addOnFailureListener { error -> alFallar(error) }
    }

    /** La ocupación de un cajón en un día; si nadie lo ha apartado, una ocupación vacía. */
    fun deCajon(
        cajon: String,
        fecha: String,
        alRecibir: (Ocupacion) -> Unit,
        alFallar: (Exception) -> Unit
    ) {
        db.collection(COLECCION_OCUPACIONES).document(idDe(cajon, fecha)).get()
            .addOnSuccessListener { documento ->
                alRecibir(documento.toObject(Ocupacion::class.java) ?: Ocupacion(cajon = cajon, fecha = fecha))
            }
            .addOnFailureListener { error -> alFallar(error) }
    }
}
