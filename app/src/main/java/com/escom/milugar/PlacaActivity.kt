@file:Suppress("DEPRECATION") // android.hardware.Camera es la API de la lección; Camera2 no se vio en clase

package com.escom.milugar

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.SurfaceTexture
import android.hardware.Camera
import android.os.Bundle
import android.util.Log
import android.view.TextureView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.escom.milugar.databinding.ActivityPlacaBinding
import com.escom.milugar.util.Extras
import com.google.android.material.snackbar.Snackbar

/**
 * Registro de placa con la vista previa de la cámara en un TextureView.
 *
 * Lote 3.8. D3.9: el TextureView necesita aceleración por hardware, así que en el emulador la
 * vista se queda en negro sin dar error; y la cámara es un permiso peligroso que se pide en
 * tiempo de ejecución. Si se niega, la placa se escribe a mano y la app sigue funcionando.
 */
class PlacaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlacaBinding
    private var camara: Camera? = null

    private val oyenteSuperficie = object : TextureView.SurfaceTextureListener {

        // La superficie ya existe: aquí se abre la cámara
        override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
            if (tienePermisoCamara()) abrirCamara(surface)
        }

        // Cambió el tamaño de la vista; la cámara ajusta la vista previa sola
        override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        }

        // La superficie se va a destruir: aquí se cierra la cámara
        override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
            cerrarCamara()
            return true // La superficie se libera sola
        }

        // Se llama con cada cuadro nuevo; no se necesita hacer nada
        override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlacaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbPlaca)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Flecha para regresar

        binding.txvCamara.surfaceTextureListener = oyenteSuperficie
        binding.btnGuardarPlaca.setOnClickListener { guardarPlaca() }

        // D3.9: no basta declararlo en el manifiesto, hay que pedirlo
        if (!tienePermisoCamara()) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.CAMERA), CODIGO_PERMISO_CAMARA
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != CODIGO_PERMISO_CAMARA) return

        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            // Si la superficie ya estaba lista antes de la respuesta, se abre la cámara ahora
            binding.txvCamara.surfaceTexture?.let { abrirCamara(it) }
        } else {
            // Sin permiso no se cierra nada: el usuario escribe la placa a mano
            Snackbar.make(binding.root, R.string.msg_permiso_camara_negado, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
        // Al volver a la pantalla se recupera la cámara que se soltó en onPause()
        val superficie = binding.txvCamara.surfaceTexture
        if (superficie != null && camara == null && tienePermisoCamara()) abrirCamara(superficie)
    }

    override fun onPause() {
        // Se suelta la cámara para que otras apps puedan usarla mientras esta no se ve
        cerrarCamara()
        super.onPause()
    }

    private fun tienePermisoCamara(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED

    private fun abrirCamara(superficie: SurfaceTexture) {
        if (camara != null) return
        try {
            val nueva = Camera.open() // Cámara trasera
            nueva.setPreviewTexture(superficie)
            nueva.setDisplayOrientation(ORIENTACION_VERTICAL) // La pantalla está fija en vertical
            nueva.startPreview()
            camara = nueva
        } catch (e: Exception) {
            // Sin cámara trasera o en uso por otra app: se avisa y se sigue con la captura manual
            Log.w(TAG, "No se pudo abrir la cámara", e)
            Snackbar.make(binding.root, R.string.msg_camara_no_disponible, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun cerrarCamara() {
        camara?.stopPreview()
        camara?.release()
        camara = null
    }

    private fun guardarPlaca() {
        val placa = binding.etPlaca.text.toString().trim().uppercase()
        if (placa.isEmpty()) {
            Snackbar.make(binding.root, R.string.msg_placa_vacia, Snackbar.LENGTH_SHORT).show()
            return
        }
        // Lote C.5: si la abrió Agregar vehículo con startActivityForResult, regresa la placa
        if (callingActivity != null) {
            val datos = Intent()
            datos.putExtra(Extras.PLACA, placa)
            setResult(RESULT_OK, datos)
            finish()
            return
        }
        // Abierta desde «Registrar placa» de Mis vehículos: sólo confirma, como en la Fase 3
        Snackbar.make(binding.root, getString(R.string.msg_placa_guardada, placa), Snackbar.LENGTH_LONG).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val TAG = "PlacaActivity"
        private const val CODIGO_PERMISO_CAMARA = 3002
        private const val ORIENTACION_VERTICAL = 90
    }
}
