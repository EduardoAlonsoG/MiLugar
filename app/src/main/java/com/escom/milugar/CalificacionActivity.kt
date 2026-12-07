package com.escom.milugar

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.escom.milugar.data.AuthRepository
import com.escom.milugar.data.CalificacionRepository
import com.escom.milugar.databinding.ActivityCalificacionBinding
import com.escom.milugar.model.Calificacion
import com.escom.milugar.util.mensajeDeError
import com.google.android.material.snackbar.Snackbar

/**
 * Calificación del servicio con un RatingBar.
 *
 * Lote 3.5: cinco estrellas en pasos de media estrella. Un cero no se registra.
 * Lote C.13: comentario opcional, y se guarda en Firestore, en calificaciones/{uid}: una por
 * cuenta. Al entrar se muestra la anterior, si existe; volver a enviar la reemplaza.
 */
class CalificacionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCalificacionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCalificacionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbCalificacion)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Flecha para regresar

        binding.btnEnviarCalificacion.setOnClickListener { enviarCalificacion() }
        cargarAnterior()
    }

    /** Lote C.13 · D5.7: la calificación anterior llega después; mientras, no se puede enviar. */
    private fun cargarAnterior() {
        val uid = AuthRepository.uidActual() ?: return
        binding.btnEnviarCalificacion.isEnabled = false
        CalificacionRepository.leer(
            uid,
            alRecibir = { anterior ->
                binding.btnEnviarCalificacion.isEnabled = true
                if (anterior != null) {
                    binding.rtbCalificacion.rating = anterior.estrellas.toFloat()
                    binding.etComentario.setText(anterior.comentario)
                }
            },
            alFallar = { error ->
                // Se puede calificar de nuevo aunque no se haya podido leer la anterior
                binding.btnEnviarCalificacion.isEnabled = true
                Snackbar.make(
                    binding.root, mensajeDeError(error, R.string.msg_error_calificacion), Snackbar.LENGTH_LONG
                ).show()
            }
        )
    }

    private fun enviarCalificacion() {
        val calificacion = binding.rtbCalificacion.rating

        // Sin tocar las estrellas el valor es 0f: se pide una calificación en lugar de guardar un cero
        if (calificacion == 0f) {
            Snackbar.make(binding.root, R.string.msg_falta_calificacion, Snackbar.LENGTH_SHORT).show()
            return
        }

        // Lote 5.6: las reglas sólo dejan escribir calificaciones/{uid} de la cuenta actual
        val uid = AuthRepository.uidActual()
        if (uid == null) {
            Snackbar.make(binding.root, R.string.msg_sin_sesion, Snackbar.LENGTH_LONG).show()
            return
        }

        val nueva = Calificacion(
            uid = uid,
            estrellas = calificacion.toDouble(),
            comentario = binding.etComentario.text.toString().trim(), // Opcional: puede ir vacío
            fecha = System.currentTimeMillis()
        )

        binding.btnEnviarCalificacion.isEnabled = false // Evita enviarla dos veces mientras responde
        CalificacionRepository.guardar(nueva) { guardada ->
            binding.btnEnviarCalificacion.isEnabled = true
            if (!guardada) {
                Snackbar.make(binding.root, R.string.msg_error_guardar_calificacion, Snackbar.LENGTH_LONG).show()
                return@guardar
            }
            // Lote 3.5: se agradece y OK regresa al perfil
            Snackbar.make(binding.root, R.string.msg_calificacion_enviada, Snackbar.LENGTH_LONG)
                .setAction(R.string.accion_ok) { finish() }
                .setActionTextColor(ContextCompat.getColor(this, R.color.blue_action))
                .show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
