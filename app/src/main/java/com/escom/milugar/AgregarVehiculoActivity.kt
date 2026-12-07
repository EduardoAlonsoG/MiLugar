package com.escom.milugar

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.data.AuthRepository
import com.escom.milugar.data.VehiculoRepository
import com.escom.milugar.databinding.ActivityAgregarVehiculoBinding
import com.escom.milugar.model.Vehiculo
import com.escom.milugar.util.Extras
import com.escom.milugar.util.mensajeDeError
import com.google.android.material.snackbar.Snackbar

/**
 * Lote C.5 · Agregar un vehículo a la cuenta, en la Realtime Database (DC.5).
 *
 * La placa se escribe a mano o se trae de PlacaActivity con startActivityForResult, igual que la
 * fecha y la hora de la selección de lugar (Lote 3.3). No puede quedar vacía ni repetirse en la
 * cuenta. Al guardar, la pantalla se cierra y Mis vehículos recarga su lista en onResume().
 */
class AgregarVehiculoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAgregarVehiculoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAgregarVehiculoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbAgregarVehiculo)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Flecha para regresar a Mis vehículos

        binding.btnUsarCamara.setOnClickListener { abrirCamara() }
        binding.btnGuardarVehiculo.setOnClickListener { guardar() }
    }

    // ---------------------------------------------------------------- Placa desde la cámara

    private fun abrirCamara() {
        @Suppress("DEPRECATION") // startActivityForResult es el mecanismo visto en clase
        startActivityForResult(Intent(this, PlacaActivity::class.java), CODIGO_PLACA)
    }

    @Deprecated("Se conserva startActivityForResult, que es el mecanismo visto en clase")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CODIGO_PLACA && resultCode == RESULT_OK && data != null) {
            binding.etPlaca.setText(data.getStringExtra(Extras.PLACA).orEmpty())
        }
    }

    // ---------------------------------------------------------------- Guardar

    private fun guardar() {
        val placa = VehiculoRepository.claveDe(binding.etPlaca.text.toString())
        val modelo = binding.etModelo.text.toString().trim()
        val color = binding.etColor.text.toString().trim()

        if (placa.isEmpty()) {
            binding.etPlaca.error = getString(R.string.msg_placa_vacia)
            return
        }
        if (modelo.isEmpty() || color.isEmpty()) {
            Snackbar.make(binding.root, R.string.msg_completa_vehiculo, Snackbar.LENGTH_SHORT).show()
            return
        }

        // Lote 5.6: sólo con sesión y con el UID de la cuenta actual
        val uid = AuthRepository.uidActual()
        if (uid == null) {
            Snackbar.make(binding.root, R.string.msg_sin_sesion, Snackbar.LENGTH_LONG).show()
            return
        }

        binding.btnGuardarVehiculo.isEnabled = false // Evita guardar dos veces mientras responde
        // Primero se leen los vehículos de la cuenta: sirven para revisar que la placa no se repita
        // y para saber si éste es el primero. D5.7: la lista llega después.
        VehiculoRepository.listar(
            uid,
            alRecibir = { actuales ->
                if (actuales.any { it.placa == placa }) {
                    binding.btnGuardarVehiculo.isEnabled = true
                    binding.etPlaca.error = getString(R.string.msg_placa_repetida, placa)
                    return@listar
                }
                // El primer vehículo de la cuenta siempre es el principal
                val principal = binding.cbPrincipal.isChecked || actuales.isEmpty()
                val nuevo = Vehiculo(placa = placa, modelo = modelo, color = color, principal = principal)
                escribir(uid, nuevo, actuales)
            },
            alFallar = { error ->
                binding.btnGuardarVehiculo.isEnabled = true
                Snackbar.make(
                    binding.root, mensajeDeError(error, R.string.msg_error_vehiculo), Snackbar.LENGTH_LONG
                ).show()
            }
        )
    }

    /**
     * Guarda el vehículo y, si es el principal y ya había otros, desmarca los demás para que nunca
     * queden dos principales.
     */
    private fun escribir(uid: String, nuevo: Vehiculo, actuales: List<Vehiculo>) {
        VehiculoRepository.guardar(uid, nuevo) { guardado ->
            if (!guardado) {
                binding.btnGuardarVehiculo.isEnabled = true
                Snackbar.make(binding.root, R.string.msg_error_vehiculo, Snackbar.LENGTH_LONG).show()
                return@guardar
            }
            if (nuevo.principal && actuales.isNotEmpty()) {
                // Si esto falla, el vehículo ya quedó guardado; sólo podría haber dos principales,
                // y tocar una tarjeta en Mis vehículos lo corrige
                VehiculoRepository.marcarPrincipal(uid, nuevo.placa, actuales + nuevo) { finish() }
            } else {
                finish()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        /** Identifica la respuesta de PlacaActivity en onActivityResult. */
        private const val CODIGO_PLACA = 3003
    }
}
