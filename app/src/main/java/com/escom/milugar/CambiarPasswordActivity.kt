package com.escom.milugar

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.data.AuthRepository
import com.escom.milugar.databinding.ActivityCambiarPasswordBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

/**
 * Lote C.3 · Cambiar la contraseña de la cuenta.
 *
 * No manda ningún correo: Firebase la cambia pidiendo la contraseña actual (sección 1.2 de
 * FASES2.md). Se abre desde el perfil con startActivityForResult y, al cambiarla, regresa
 * RESULT_OK para que el perfil lo confirme. La sesión sigue abierta con la contraseña nueva.
 */
class CambiarPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCambiarPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCambiarPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbCambiarPassword)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Flecha para regresar al perfil

        binding.btnCambiarPassword.setOnClickListener { cambiar() }
    }

    private fun cambiar() {
        // trim(), igual que al crear la cuenta y al iniciar sesión (Lotes 5.1 y 5.2)
        val actual = binding.etPasswordActual.text.toString().trim()
        val nueva = binding.etPasswordNueva.text.toString().trim()
        val confirmacion = binding.etPasswordConfirmacion.text.toString().trim()

        // Validaciones antes de llamar a Firebase
        if (actual.isEmpty() || nueva.isEmpty() || confirmacion.isEmpty()) {
            avisar(R.string.msg_registro_campos_vacios)
            return
        }
        if (nueva.length < LARGO_MINIMO) {
            avisar(R.string.msg_password_debil)
            return
        }
        if (nueva != confirmacion) {
            avisar(R.string.msg_passwords_distintas)
            return
        }
        if (nueva == actual) {
            avisar(R.string.msg_password_igual)
            return
        }

        binding.btnCambiarPassword.isEnabled = false // Evita mandarla dos veces mientras responde
        // D5.7: la respuesta llega después
        AuthRepository.cambiarPassword(actual, nueva) { error ->
            if (error == null) {
                setResult(RESULT_OK)
                finish()
                return@cambiarPassword
            }
            binding.btnCambiarPassword.isEnabled = true
            avisar(mensajeDeCambio(error))
        }
    }

    /**
     * Un mensaje concreto según la excepción. Con la protección contra enumeración de correos que
     * Firebase activa por omisión, una contraseña actual incorrecta llega como credencial inválida.
     */
    private fun mensajeDeCambio(error: Exception): Int = when (error) {
        is FirebaseAuthWeakPasswordException -> R.string.msg_password_debil
        is FirebaseAuthInvalidCredentialsException -> R.string.msg_password_actual_incorrecta
        is FirebaseTooManyRequestsException -> R.string.msg_demasiados_intentos
        is FirebaseNetworkException -> R.string.msg_sin_conexion
        else -> R.string.msg_error_cambiar_password
    }

    private fun avisar(mensaje: Int) {
        // D2.2: binding.root como vista
        Snackbar.make(binding.root, mensaje, Snackbar.LENGTH_LONG).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        /** El mínimo que acepta Firebase Authentication. */
        private const val LARGO_MINIMO = 6
    }
}
