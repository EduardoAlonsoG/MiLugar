package com.escom.milugar

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.data.AuthRepository
import com.escom.milugar.data.MensajeRepository
import com.escom.milugar.databinding.ActivityContactanosBinding
import com.escom.milugar.model.Mensaje
import com.google.android.material.snackbar.Snackbar

/**
 * Lote C.12 · Contáctanos: teléfono, ubicación y horario de atención, y un formulario.
 *
 * No manda correos (sección 1.2 de FASES2.md). «Llamar» abre el marcador con el número escrito
 * mediante un intent implícito (DC.4), y el formulario se guarda en Firestore, en mensajes/{id};
 * el equipo lo lee en la consola.
 */
class ContactanosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityContactanosBinding

    /** Nombre del perfil, para que el equipo sepa quién escribe. Llega después (D5.7). */
    private var nombre = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContactanosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbContactanos)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Flecha para regresar al menú

        binding.btnLlamar.setOnClickListener { llamar() }
        binding.btnEnviarMensaje.setOnClickListener { enviar() }

        leerNombre()
    }

    /**
     * DC.4 · ACTION_DIAL sólo abre el marcador con el número escrito; quien llama es el usuario,
     * así que no hace falta el permiso CALL_PHONE.
     */
    private fun llamar() {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse(getString(R.string.uri_telefono_contacto)))
        try {
            startActivity(intent)
        } catch (error: ActivityNotFoundException) {
            // Por ejemplo, una tableta sin marcador
            Snackbar.make(binding.root, R.string.msg_sin_marcador, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun leerNombre() {
        val uid = AuthRepository.uidActual() ?: return
        AuthRepository.leerPerfil(
            uid,
            alRecibir = { perfil -> nombre = perfil.nombre },
            alFallar = { } // El mensaje se puede mandar sin nombre: lleva el UID y el correo
        )
    }

    private fun enviar() {
        val asunto = binding.etAsunto.text.toString().trim()
        val texto = binding.etMensaje.text.toString().trim()
        if (asunto.isEmpty() || texto.isEmpty()) {
            Snackbar.make(binding.root, R.string.msg_completa_mensaje, Snackbar.LENGTH_SHORT).show()
            return
        }

        // Lote 5.6: las reglas sólo dejan crear mensajes con el UID de la cuenta actual
        val uid = AuthRepository.uidActual()
        if (uid == null) {
            Snackbar.make(binding.root, R.string.msg_sin_sesion, Snackbar.LENGTH_LONG).show()
            return
        }

        val mensaje = Mensaje(
            uid = uid,
            nombre = nombre,
            correo = AuthRepository.auth.currentUser?.email.orEmpty(),
            asunto = asunto,
            texto = texto,
            enviado = System.currentTimeMillis()
        )

        binding.btnEnviarMensaje.isEnabled = false // Evita mandarlo dos veces mientras responde
        MensajeRepository.enviar(mensaje) { guardado ->
            binding.btnEnviarMensaje.isEnabled = true
            if (!guardado) {
                Snackbar.make(binding.root, R.string.msg_error_mensaje, Snackbar.LENGTH_LONG).show()
                return@enviar
            }
            binding.etAsunto.text.clear()
            binding.etMensaje.text.clear()
            Snackbar.make(binding.root, R.string.msg_mensaje_enviado, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
