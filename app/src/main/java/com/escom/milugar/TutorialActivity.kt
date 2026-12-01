package com.escom.milugar

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.MediaController
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.databinding.ActivityTutorialBinding
import com.google.android.material.snackbar.Snackbar

/**
 * Tutorial de uso reproducido con un VideoView.
 *
 * Lote 3.7 · D3.8: el archivo vive en res/raw con nombre en minúsculas, sin espacios ni acentos
 * (tutorial_milugar.mp4), y setAnchorView() hace que los controles se dibujen sobre el video.
 */
class TutorialActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTutorialBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTutorialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbTutorial)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Flecha para regresar

        reproducirTutorial()
    }

    private fun reproducirTutorial() {
        val controles = MediaController(this)
        // D3.8: sin el ancla los controles quedan pegados al borde de la pantalla
        controles.setAnchorView(binding.vvTutorial)
        binding.vvTutorial.setMediaController(controles)

        // El lote construye el Uri con R.raw.tutorial_milugar. Mientras el video no esté en
        // res/raw esa referencia no compila, así que se usa la forma equivalente por nombre:
        // android.resource://paquete/raw/nombre. Con el archivo en su lugar las dos funcionan igual.
        val uri = Uri.parse("android.resource://$packageName/raw/$VIDEO_TUTORIAL")
        binding.vvTutorial.setVideoURI(uri)

        // Si el archivo falta o no se puede leer, se avisa en lugar de mostrar el diálogo del sistema
        binding.vvTutorial.setOnErrorListener { _, que, extra ->
            Log.w(TAG, "No se pudo reproducir el tutorial (what=$que, extra=$extra)")
            Snackbar.make(binding.root, R.string.msg_video_no_disponible, Snackbar.LENGTH_LONG).show()
            true // El error ya se atendió
        }

        binding.vvTutorial.start()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val TAG = "TutorialActivity"

        /** Nombre del recurso en res/raw, sin extensión (D3.8). */
        private const val VIDEO_TUTORIAL = "tutorial_milugar"
    }
}
