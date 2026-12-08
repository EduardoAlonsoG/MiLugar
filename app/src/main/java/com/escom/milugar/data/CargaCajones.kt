package com.escom.milugar.data

import android.content.Context
import com.escom.milugar.R
import com.escom.milugar.model.Cajon
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException

/**
 * TEMPORAL · Lote C.0. Carga única del catálogo de cajones en Firestore (DC.2).
 *
 * La carga del C.7 nunca llegó a Firestore y la colección `cajones` no existe. Este archivo, el
 * elemento «Cargar cajones» del menú de la selección y sus cadenas se borran en cuanto la consola
 * muestre los 100 documentos.
 *
 * - Nivel 1: serie A, de A-01 a A-50. Nivel 2: serie B, de B-01 a B-50.
 * - Zonas por tramos: del 01 al 20 alumnos, del 21 al 40 docentes y del 41 al 50 visitas.
 *
 * Para que funcione, la regla de `cajones` debe estar un momento en
 * `allow write: if request.auth != null;`. Después se regresa a `if false`.
 */
object CargaCajones {

    private const val COLECCION_CAJONES = "cajones"
    private const val CAJONES_POR_NIVEL = 50
    private const val FIN_ZONA_ALUMNOS = 20
    private const val FIN_ZONA_DOCENTES = 40

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    /** Los 100 cajones del catálogo. Los textos vienen de strings.xml (D0.3). */
    private fun generar(context: Context): List<Cajon> {
        val zonas = context.resources.getStringArray(R.array.zonas_carga)
        val cajones = mutableListOf<Cajon>()
        for (nivel in 1..2) {
            val serie = context.getString(if (nivel == 1) R.string.serie_nivel_1 else R.string.serie_nivel_2)
            for (numero in 1..CAJONES_POR_NIVEL) {
                val zona = when {
                    numero <= FIN_ZONA_ALUMNOS -> zonas[0]
                    numero <= FIN_ZONA_DOCENTES -> zonas[1]
                    else -> zonas[2]
                }
                val clave = context.getString(R.string.formato_clave_cajon, serie, numero)
                cajones.add(Cajon(clave = clave, nivel = nivel, zona = zona))
            }
        }
        return cajones
    }

    /**
     * Escribe cada cajón en cajones/{clave}. D5.7: las respuestas llegan después y todas al hilo
     * principal, así que contarlas aquí es seguro.
     *
     * @param alTerminar cuántos se escribieron, cuántos fallaron y si alguno falló por las reglas
     */
    fun cargar(context: Context, alTerminar: (escritos: Int, fallidos: Int, sinPermiso: Boolean) -> Unit) {
        val cajones = generar(context)
        var escritos = 0
        var fallidos = 0
        var sinPermiso = false
        for (cajon in cajones) {
            db.collection(COLECCION_CAJONES).document(cajon.clave).set(cajon)
                .addOnCompleteListener { tarea ->
                    // Un solo listener: así cada respuesta se cuenta antes de revisar si ya son todas
                    if (tarea.isSuccessful) {
                        escritos++
                    } else {
                        fallidos++
                        val error = tarea.exception
                        if (error is FirebaseFirestoreException &&
                            error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                        ) {
                            sinPermiso = true
                        }
                    }
                    if (escritos + fallidos == cajones.size) alTerminar(escritos, fallidos, sinPermiso)
                }
        }
    }
}
