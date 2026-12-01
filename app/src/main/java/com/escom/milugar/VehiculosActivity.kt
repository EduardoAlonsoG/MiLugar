package com.escom.milugar

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.escom.milugar.databinding.ActivityVehiculosBinding
import com.google.android.material.snackbar.Snackbar

class VehiculosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVehiculosBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVehiculosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbVehiculos)
        configurarNavegacionInferior(binding.root, R.id.nav_vehiculos)

        // Pantalla Agregar vehículo aún no diseñada en Figma (sección 10)
        binding.btnAgregarVehiculo.setOnClickListener { mostrarProximamente() }

        binding.btnEliminarVehiculo.setOnClickListener { confirmarEliminacion() }

        // Fase 3 (Lote 3.9)
        binding.btnRegistrarPlaca.setOnClickListener {
            startActivity(Intent(this, PlacaActivity::class.java))
        }
    }

    /** D2.7: AlertDialog de AppCompat. Sólo el botón positivo elimina. */
    private fun confirmarEliminacion() {
        AlertDialog.Builder(this)
            .setTitle(R.string.dlg_eliminar_vehiculo_titulo)
            .setMessage(R.string.dlg_eliminar_vehiculo_mensaje)
            .setPositiveButton(R.string.accion_si) { _, _ -> eliminarVehiculo() }
            .setNegativeButton(R.string.accion_no, null)
            .show()
    }

    /**
     * Fase 2: el vehículo es una tarjeta fija en el XML, así que "eliminar" la oculta con GONE
     * (libera su espacio y el botón Agregar sube). DESHACER la vuelve a mostrar.
     */
    private fun eliminarVehiculo() {
        binding.rlTarjetaVehiculo.visibility = View.GONE

        // D2.2: binding.root como vista
        Snackbar.make(binding.root, R.string.msg_vehiculo_eliminado, Snackbar.LENGTH_LONG)
            .setAction(R.string.accion_deshacer) {
                binding.rlTarjetaVehiculo.visibility = View.VISIBLE
            }
            .setActionTextColor(ContextCompat.getColor(this, R.color.blue_action))
            .show()
    }
}
