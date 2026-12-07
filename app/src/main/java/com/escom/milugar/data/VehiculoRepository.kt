package com.escom.milugar.data

import com.escom.milugar.model.Vehiculo
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

/**
 * Vehículos de la cuenta en la Realtime Database: usuarios/{uid}/vehiculos/{placa} (DC.5).
 * Las reglas de usuarios/{uid} ya los protegen: cada cuenta sólo lee y escribe los suyos.
 *
 * D5.7: todas las llamadas son asíncronas; el resultado llega a la función que se pasa.
 * Lotes que la usan: C.4 (lista), C.5 (agregar), C.6 (Spinner).
 */
object VehiculoRepository {

    private const val NODO_USUARIOS = "usuarios"
    private const val NODO_VEHICULOS = "vehiculos"
    private const val CAMPO_PRINCIPAL = "principal"

    /** Caracteres que la Realtime Database no acepta en una clave. */
    private val PROHIBIDOS = Regex("[.#$\\[\\]/]")

    private fun vehiculos(uid: String): DatabaseReference =
        FirebaseDatabase.getInstance().getReference(NODO_USUARIOS).child(uid).child(NODO_VEHICULOS)

    /** La placa en mayúsculas, sin espacios a los lados y sin caracteres prohibidos en una clave. */
    fun claveDe(placa: String): String = placa.trim().uppercase().replace(PROHIBIDOS, "-")

    /** Los vehículos de la cuenta, el principal primero y luego por placa. */
    fun listar(uid: String, alRecibir: (List<Vehiculo>) -> Unit, alFallar: (Exception) -> Unit) {
        vehiculos(uid).get()
            .addOnSuccessListener { nodo ->
                val lista = nodo.children.mapNotNull { it.getValue(Vehiculo::class.java) }
                alRecibir(lista.sortedWith(compareByDescending<Vehiculo> { it.principal }.thenBy { it.placa }))
            }
            .addOnFailureListener { error -> alFallar(error) }
    }

    /** Si la cuenta ya tiene un vehículo con esa placa (Lote C.5). */
    fun existe(uid: String, placa: String, alRecibir: (Boolean) -> Unit, alFallar: (Exception) -> Unit) {
        vehiculos(uid).child(claveDe(placa)).get()
            .addOnSuccessListener { nodo -> alRecibir(nodo.exists()) }
            .addOnFailureListener { error -> alFallar(error) }
    }

    /** Guarda o reemplaza el vehículo, con la placa como clave del nodo. */
    fun guardar(uid: String, vehiculo: Vehiculo, alTerminar: (Boolean) -> Unit) {
        val placa = claveDe(vehiculo.placa)
        vehiculos(uid).child(placa).setValue(vehiculo.copy(placa = placa))
            .addOnSuccessListener { alTerminar(true) }
            .addOnFailureListener { alTerminar(false) }
    }

    fun eliminar(uid: String, placa: String, alTerminar: (Boolean) -> Unit) {
        vehiculos(uid).child(claveDe(placa)).removeValue()
            .addOnSuccessListener { alTerminar(true) }
            .addOnFailureListener { alTerminar(false) }
    }

    /**
     * Marca un vehículo como principal y desmarca los demás, en una sola escritura, para que nunca
     * queden dos principales.
     */
    fun marcarPrincipal(
        uid: String,
        placa: String,
        todos: List<Vehiculo>,
        alTerminar: (Boolean) -> Unit
    ) {
        val elegida = claveDe(placa)
        val cambios = HashMap<String, Any>()
        for (vehiculo in todos) {
            val clave = claveDe(vehiculo.placa)
            cambios["$clave/$CAMPO_PRINCIPAL"] = clave == elegida
        }
        vehiculos(uid).updateChildren(cambios)
            .addOnSuccessListener { alTerminar(true) }
            .addOnFailureListener { alTerminar(false) }
    }
}
