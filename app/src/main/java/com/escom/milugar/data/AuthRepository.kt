package com.escom.milugar.data

import com.escom.milugar.model.Usuario
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

/**
 * Cuentas (Firebase Authentication) y perfiles (Realtime Database, nodo usuarios).
 *
 * D5.7: las llamadas son asíncronas. Ninguna función devuelve el dato con return: reciben la
 * función que se ejecuta cuando llega la respuesta.
 */
object AuthRepository {

    private const val NODO_USUARIOS = "usuarios"
    private const val CAMPO_NOMBRE = "nombre"
    private const val CAMPO_BOLETA = "boleta"
    private const val CAMPO_CARRERA = "carrera"

    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val usuarios = FirebaseDatabase.getInstance().getReference(NODO_USUARIOS)

    /** UID de la sesión actual, o null si nadie ha iniciado sesión. */
    fun uidActual(): String? = auth.currentUser?.uid

    /**
     * Lote 5.3 · Guarda el perfil con el UID como clave del nodo (D5.6), no con push().key, para
     * poder encontrar después qué nodo corresponde a qué cuenta.
     */
    fun guardarPerfil(uid: String, perfil: Usuario, alTerminar: (Boolean) -> Unit) {
        usuarios.child(uid).setValue(perfil)
            .addOnSuccessListener { alTerminar(true) }
            .addOnFailureListener { alTerminar(false) }
    }

    /** Lote 5.3 · Lee el perfil de usuarios/{uid}. Si el nodo no existe, entrega un perfil vacío. */
    fun leerPerfil(uid: String, alRecibir: (Usuario) -> Unit, alFallar: (Exception) -> Unit) {
        usuarios.child(uid).get()
            .addOnSuccessListener { nodo ->
                alRecibir(nodo.getValue(Usuario::class.java) ?: Usuario())
            }
            .addOnFailureListener { error -> alFallar(error) }
    }

    /**
     * Lote C.2 · Cambia nombre, boleta y carrera. Con updateChildren() y no con setValue(): el
     * nodo usuarios/{uid} también guarda los vehículos (DC.5), y setValue() los borraría. El correo
     * no se toca (sección 1.2 de FASES2.md).
     */
    fun actualizarDatos(
        uid: String,
        nombre: String,
        boleta: String,
        carrera: String,
        alTerminar: (Boolean) -> Unit
    ) {
        val cambios = HashMap<String, Any>()
        cambios[CAMPO_NOMBRE] = nombre
        cambios[CAMPO_BOLETA] = boleta
        cambios[CAMPO_CARRERA] = carrera
        usuarios.child(uid).updateChildren(cambios)
            .addOnSuccessListener { alTerminar(true) }
            .addOnFailureListener { alTerminar(false) }
    }

    /**
     * Lote C.3 · Cambia la contraseña sin mandar ningún correo. Firebase sólo deja cambiarla si la
     * sesión es reciente, así que primero se vuelve a autenticar con la contraseña actual y, si es
     * correcta, se guarda la nueva.
     *
     * @param alTerminar recibe null si se cambió, o la excepción para elegir el mensaje
     */
    fun cambiarPassword(actual: String, nueva: String, alTerminar: (Exception?) -> Unit) {
        val usuario = auth.currentUser
        val correo = usuario?.email
        if (usuario == null || correo == null) {
            alTerminar(IllegalStateException(SIN_SESION))
            return
        }
        val credencial = EmailAuthProvider.getCredential(correo, actual)
        usuario.reauthenticate(credencial)
            .addOnSuccessListener {
                usuario.updatePassword(nueva)
                    .addOnSuccessListener { alTerminar(null) }
                    .addOnFailureListener { error -> alTerminar(error) }
            }
            .addOnFailureListener { error -> alTerminar(error) }
    }

    /** Texto interno de la excepción cuando no hay sesión; nunca se muestra al usuario. */
    private const val SIN_SESION = "Sin sesión"

    /** Lote 5.2 · Cierra la sesión de Firebase. */
    fun cerrarSesion() {
        auth.signOut()
    }
}
