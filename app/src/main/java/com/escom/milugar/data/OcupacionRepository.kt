package com.escom.milugar.data

import com.escom.milugar.model.Cajon
import com.escom.milugar.model.GeometriaCampus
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

    /**
     * Lote C.17 · La única regla de disponibilidad de la app: la usan la lista de cada nivel
     * (LoteFragment) y el mapa (MapaCampusActivity y DetalleLoteActivity). Lee las ocupaciones
     * del día y marca cada cajón como libre si ningún bloque se cruza con [inicio, fin) (DC.6).
     * Los cajones que no tienen ocupación ese día quedan libres.
     */
    fun marcarDisponibles(
        cajones: List<Cajon>,
        fecha: String,
        inicio: Int,
        fin: Int,
        alTerminar: (List<Cajon>) -> Unit,
        alFallar: (Exception) -> Unit
    ) {
        delDia(
            fecha,
            alRecibir = { ocupaciones ->
                // Una ocupación por cajón en ese día (DC.6), así que se buscan por clave
                val porCajon = ocupaciones.associateBy { it.cajon }
                for (cajon in cajones) {
                    cajon.disponible = porCajon[cajon.clave]?.estaLibre(inicio, fin) ?: true
                }
                alTerminar(cajones)
            },
            alFallar = alFallar
        )
    }

    /**
     * Lote C.17 · Cuántos cajones libres tiene cada estacionamiento en [inicio, fin) de ese día,
     * con la misma regla de [marcarDisponibles]. Lo usan los dos mapas del campus.
     *
     * @param alTerminar los libres por id de estacionamiento, y true si hay cajones pero ninguno
     *        dice en qué estacionamiento está (falta asignar `lote`, DC.10)
     */
    fun libresPorLote(
        fecha: String,
        inicio: Int,
        fin: Int,
        alTerminar: (libres: Map<String, Int>, sinAsignar: Boolean) -> Unit,
        alFallar: (Exception) -> Unit
    ) {
        CajonRepository.todos(
            alRecibir = { cajones ->
                marcarDisponibles(
                    cajones, fecha, inicio, fin,
                    alTerminar = { marcados ->
                        val libres = marcados.filter { it.disponible }.groupingBy { it.lote }.eachCount()
                        val sinAsignar = marcados.isNotEmpty() &&
                            marcados.none { GeometriaCampus.lote(it.lote) != null }
                        alTerminar(libres, sinAsignar)
                    },
                    alFallar = alFallar
                )
            },
            alFallar = alFallar
        )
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
