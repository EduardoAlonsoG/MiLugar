package com.escom.milugar

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.data.AuthRepository
import com.escom.milugar.databinding.ActivityCrearCuentaBinding
import com.escom.milugar.model.Usuario
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

/**
 * Lote 5.1 · Registro de cuenta con Firebase Authentication.
 *
 * Valida antes de llamar a Firebase. Si la cuenta se crea, guarda el perfil en Realtime Database
 * (Lote 5.3) y abre la bienvenida.
 */
class CrearCuentaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCrearCuentaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCrearCuentaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbCrearCuenta)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Flecha para regresar al login

        val carreras = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, resources.getStringArray(R.array.carreras)
        )
        carreras.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spCarrera.adapter = carreras

        binding.btnCrearCuenta.setOnClickListener { crearCuenta() }
    }

    private fun crearCuenta() {
        // trim(): un espacio de más haría que Firebase lo tomara como otra cuenta
        val nombre = binding.etNombre.text.toString().trim()
        val boleta = binding.etBoleta.text.toString().trim()
        val correo = binding.etCorreo.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val carrera = binding.spCarrera.selectedItem?.toString().orEmpty()

        // Validaciones antes de llamar a Firebase
        if (nombre.isEmpty() || boleta.isEmpty() || correo.isEmpty() || password.isEmpty()) {
            avisar(R.string.msg_registro_campos_vacios)
            return
        }
        if (!esCorreoInstitucional(correo)) {
            avisar(R.string.msg_correo_no_institucional)
            return
        }

        binding.btnCrearCuenta.isEnabled = false // Evita crear la cuenta dos veces
        AuthRepository.auth.createUserWithEmailAndPassword(correo, password)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    val uid = tarea.result?.user?.uid
                    if (uid == null) {
                        binding.btnCrearCuenta.isEnabled = true
                        avisar(R.string.msg_error_registro)
                        return@addOnCompleteListener
                    }
                    val perfil = Usuario(nombre = nombre, boleta = boleta, correo = correo, carrera = carrera)
                    // La cuenta ya existe aunque el perfil falle: se sigue a la bienvenida de todos modos
                    AuthRepository.guardarPerfil(uid, perfil) { abrirBienvenida() }
                } else {
                    binding.btnCrearCuenta.isEnabled = true
                    avisar(mensajeDeRegistro(tarea.exception))
                }
            }
    }

    /**
     * Decisión del Lote 0: alumnos con @alumno.ipn.mx y docentes o personal con @ipn.mx. Son dos
     * comprobaciones porque «@ipn.mx» no cubre a «@alumno.ipn.mx»: antes de ipn.mx va un punto.
     */
    private fun esCorreoInstitucional(correo: String): Boolean {
        val minusculas = correo.lowercase()
        return minusculas.endsWith(getString(R.string.dominio_alumno)) ||
            minusculas.endsWith(getString(R.string.dominio_ipn))
    }

    /** Un mensaje concreto según el tipo de excepción, y uno genérico para lo demás. */
    private fun mensajeDeRegistro(error: Exception?): Int = when (error) {
        is FirebaseAuthWeakPasswordException -> R.string.msg_password_debil
        is FirebaseAuthInvalidCredentialsException -> R.string.msg_correo_invalido
        is FirebaseAuthUserCollisionException -> R.string.msg_correo_en_uso
        else -> R.string.msg_error_registro
    }

    private fun abrirBienvenida() {
        startActivity(Intent(this, BienvenidaActivity::class.java))
        finish() // Atrás desde la bienvenida no regresa al formulario
    }

    private fun avisar(mensaje: Int) {
        // D2.2: binding.root como vista
        Snackbar.make(binding.root, mensaje, Snackbar.LENGTH_LONG).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
