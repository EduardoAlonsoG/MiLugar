package com.escom.milugar

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.databinding.ActivityRecuperarPasswordBinding

class RecuperarPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecuperarPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecuperarPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnEnviarEnlace.setOnClickListener { enviarEnlace() }

        // Login sigue debajo en el back stack, basta con cerrar esta pantalla
        binding.tvVolver.setOnClickListener { finish() }
    }

    private fun enviarEnlace() {
        if (binding.etCorreo.text.toString().trim().isEmpty()) {
            Toast.makeText(this, R.string.error_correo_vacio, Toast.LENGTH_SHORT).show()
            return
        }

        // Fase 1: no se envía nada, solo se simula
        Toast.makeText(this, R.string.enlace_enviado, Toast.LENGTH_LONG).show()
        finish()
    }
}
