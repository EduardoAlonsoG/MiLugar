package com.escom.milugar.data

import com.escom.milugar.model.Bloque
import com.escom.milugar.model.Ocupacion
import com.escom.milugar.model.Reserva
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Reservas en Cloud Firestore, colección reservas.
 *
 * D5.7: las llamadas son asíncronas; el resultado llega a la función que se pasa como parámetro.
 */
object ReservaRepository {

    private const val COLECCION_RESERVAS = "reservas"
    private const val CAMPO_UID = "uid"
    private const val CAMPO_ESTADO = "estado"

    // Getter y no una instancia guardada: así no queda un Context en un campo estático (lint)
    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    /** Lote C.9 · Cómo terminó un intento de apartar. */
    enum class Resultado {
        /** La reserva y su bloque quedaron guardados. */
        GUARDADA,

        /** Otra reserva ya tiene un horario que se cruza con éste; no se escribió nada. */
        OCUPADO,

        /** Sin red, permiso denegado u otro problema; no se escribió nada. */
        ERROR
    }

    /**
     * Lote C.9 · Aparta un cajón sin traslapes (DC.1). En una transacción de Firestore:
     *
     * 1. Lee la ocupación del cajón en ese día (DC.6); si no existe, el cajón no tiene bloques.
     * 2. Si algún bloque se cruza con [inicio, fin), termina sin escribir nada.
     * 3. Si está libre, escribe en un solo paso el bloque nuevo y el documento de la reserva.
     *
     * Si otra persona escribe la misma ocupación mientras tanto, Firestore repite la transacción
     * con el dato nuevo, así que de dos apartados al mismo tiempo sólo uno queda guardado.
     *
     * D5.9: el documento de la reserva se llama igual que el folio. D5.7: el resultado llega
     * después, a [alTerminar].
     *
     * @param inicio minuto de entrada desde la medianoche
     * @param fin minuto de salida; puede pasar de 1440 (DC.7)
     */
    fun apartar(reserva: Reserva, inicio: Int, fin: Int, alTerminar: (Resultado) -> Unit) {
        val refOcupacion = db.collection(OcupacionRepository.COLECCION_OCUPACIONES)
            .document(OcupacionRepository.idDe(reserva.cajon, reserva.fecha))
        val refReserva = db.collection(COLECCION_RESERVAS).document(reserva.folio)

        db.runTransaction { transaccion ->
            // En una transacción, todas las lecturas van antes que las escrituras
            val ocupacion = transaccion.get(refOcupacion).toObject(Ocupacion::class.java)
                ?: Ocupacion(cajon = reserva.cajon, fecha = reserva.fecha)

            if (!ocupacion.estaLibre(inicio, fin)) {
                false // Alguien ganó el cajón: no se escribe nada
            } else {
                ocupacion.bloques = ocupacion.bloques + Bloque(reserva.folio, inicio, fin)
                transaccion.set(refOcupacion, ocupacion)
                transaccion.set(refReserva, reserva)
                true
            }
        }
            .addOnSuccessListener { guardada ->
                alTerminar(if (guardada) Resultado.GUARDADA else Resultado.OCUPADO)
            }
            .addOnFailureListener { alTerminar(Resultado.ERROR) }
    }

    /**
     * Lote C.10 · Cancela una reserva activa. En una transacción, para que no quede a medias:
     *
     * 1. Lee la reserva y la ocupación de su cajón y día (todas las lecturas van primero).
     * 2. Si la reserva ya no está activa, termina sin escribir nada.
     * 3. Cambia el estado a cancelada y quita su bloque (por el folio), así el cajón vuelve a
     *    quedar libre en ese horario.
     *
     * @param alTerminar true si quedó cancelada
     */
    fun cancelar(reserva: Reserva, alTerminar: (Boolean) -> Unit) {
        val refReserva = db.collection(COLECCION_RESERVAS).document(reserva.folio)
        val refOcupacion = db.collection(OcupacionRepository.COLECCION_OCUPACIONES)
            .document(OcupacionRepository.idDe(reserva.cajon, reserva.fecha))

        db.runTransaction { transaccion ->
            val guardada = transaccion.get(refReserva).toObject(Reserva::class.java)
            val ocupacion = transaccion.get(refOcupacion).toObject(Ocupacion::class.java)

            if (guardada == null || guardada.estado != Reserva.ESTADO_ACTIVA) {
                false
            } else {
                transaccion.update(refReserva, CAMPO_ESTADO, Reserva.ESTADO_CANCELADA)
                if (ocupacion != null) {
                    ocupacion.bloques = ocupacion.bloques.filter { it.folio != reserva.folio }
                    transaccion.set(refOcupacion, ocupacion)
                }
                true
            }
        }
            .addOnSuccessListener { cancelada -> alTerminar(cancelada) }
            .addOnFailureListener { alTerminar(false) }
    }

    /**
     * Lote 5.5 · Las reservas de una cuenta, de la fecha más reciente a la más antigua.
     *
     * El orden se hace aquí y no con orderBy("fecha") en la consulta, por dos razones: whereEqualTo
     * sobre uid más orderBy sobre fecha obliga a crear un índice compuesto en la consola, y la
     * fecha se guarda como texto dd/MM/yyyy, que ordenado como texto queda mal (el día va primero).
     */
    fun misReservas(uid: String, alRecibir: (List<Reserva>) -> Unit, alFallar: (Exception) -> Unit) {
        db.collection(COLECCION_RESERVAS)
            .whereEqualTo(CAMPO_UID, uid)
            .get()
            .addOnSuccessListener { resultado ->
                val reservas = resultado.documents.mapNotNull { it.toObject(Reserva::class.java) }
                alRecibir(reservas.sortedByDescending { claveDeOrden(it.fecha) })
            }
            .addOnFailureListener { error -> alFallar(error) }
    }

    /** dd/MM/yyyy → yyyyMMdd, que sí se ordena bien como texto. */
    private fun claveDeOrden(fecha: String): String {
        val partes = fecha.split("/")
        return if (partes.size == 3) partes[2] + partes[1] + partes[0] else fecha
    }
}
