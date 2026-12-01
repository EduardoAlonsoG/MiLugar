package com.escom.milugar

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.escom.milugar.databinding.ActivityCalificacionBinding
import com.google.android.material.snackbar.Snackbar

/**
 * Calificación del servicio con un RatingBar.
 *
 * Lote 3.5: cinco estrellas en pasos de media estrella. Un cero no se registra.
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
    }

    private fun enviarCalificacion() {
        val calificacion = binding.rtbCalificacion.rating

        // Sin tocar las estrellas el valor es 0f: se pide una calificación en lugar de guardar un cero
        if (calificacion == 0f) {
            Snackbar.make(binding.root, R.string.msg_falta_calificacion, Snackbar.LENGTH_SHORT).show()
            return
        }

        // Fase 3: la calificación no se guarda en ningún lado; sólo se agradece (datos estáticos)
        Snackbar.make(binding.root, R.string.msg_calificacion_enviada, Snackbar.LENGTH_LONG)
            .setAction(R.string.accion_ok) { finish() }
            .setActionTextColor(ContextCompat.getColor(this, R.color.blue_action))
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
