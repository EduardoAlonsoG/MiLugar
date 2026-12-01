package com.escom.milugar

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.data.AuthRepository
import com.escom.milugar.databinding.ActivityLoginBinding
import com.google.android.material.snackbar.Snackbar

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnIngresar.setOnClickListener { ingresar() }

        binding.tvOlvidastePassword.setOnClickListener {
            startActivity(Intent(this, RecuperarPasswordActivity::class.java))
        }

        // Lote 5.1. Antes era android:onClick en el XML (D0.2)
        binding.tvCrearCuenta.setOnClickListener {
            startActivity(Intent(this, CrearCuentaActivity::class.java))
        }
    }

    /** Lote 5.2 · Si ya hay sesión, se salta el login. Así la sesión persiste entre ejecuciones. */
    override fun onStart() {
        super.onStart()
        if (AuthRepository.auth.currentUser != null) abrirMenuPrincipal()
    }

    /** Lote 5.2 · Inicio de sesión real con Firebase Authentication. */
    private fun ingresar() {
        // trim() en los dos: un espacio de más hace que Firebase no encuentre la cuenta
        val correo = binding.etUsuario.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (correo.isEmpty() || password.isEmpty()) {
            // D2.2: el Snackbar siempre recibe binding.root
            Snackbar.make(binding.root, R.string.msg_login_campos_vacios, Snackbar.LENGTH_SHORT).show()
            return
        }

        binding.btnIngresar.isEnabled = false // Evita dos intentos a la vez
        AuthRepository.auth.signInWithEmailAndPassword(correo, password)
            .addOnCompleteListener { tarea ->
                binding.btnIngresar.isEnabled = true
                if (tarea.isSuccessful) {
                    abrirMenuPrincipal()
                } else {
                    // Un solo mensaje: no se dice si falló el correo o la contraseña
                    Snackbar.make(binding.root, R.string.msg_credenciales_incorrectas, Snackbar.LENGTH_LONG).show()
                }
            }
    }

    private fun abrirMenuPrincipal() {
        startActivity(Intent(this, MenuPrincipalActivity::class.java))
        finish() // Para que "atrás" desde el menú no regrese al login
    }
}
