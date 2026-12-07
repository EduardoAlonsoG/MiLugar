package com.escom.milugar

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.escom.milugar.data.AuthRepository
import com.escom.milugar.data.VehiculoAdapter
import com.escom.milugar.data.VehiculoRepository
import com.escom.milugar.databinding.ActivityVehiculosBinding
import com.escom.milugar.model.Vehiculo
import com.escom.milugar.util.mensajeDeError
import com.google.android.material.snackbar.Snackbar

/**
 * Mis vehículos.
 *
 * - Fase 2: diálogo para eliminar y Snackbar con DESHACER (Lote 2.4).
 * - Fase 3: acceso al registro de placa con la cámara (Lote 3.9).
 * - Lote C.4: la tarjeta fija se vuelve un RecyclerView con los vehículos de la cuenta, guardados
 *   en la Realtime Database (DC.5). Tocar una tarjeta marca ese vehículo como principal.
 */
class VehiculosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVehiculosBinding

    private val vehiculos = mutableListOf<Vehiculo>()
    private lateinit var adaptador: VehiculoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVehiculosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbVehiculos)
        configurarNavegacionInferior(binding.root, R.id.nav_vehiculos)

        adaptador = VehiculoAdapter(
            vehiculos,
            alTocar = { vehiculo -> marcarPrincipal(vehiculo) },
            alEliminar = { vehiculo -> confirmarEliminacion(vehiculo) }
        )
        binding.rvVehiculos.layoutManager = LinearLayoutManager(this)
        binding.rvVehiculos.adapter = adaptador

        // Lote C.5: al volver, onResume() recarga la lista con el vehículo nuevo
        binding.btnAgregarVehiculo.setOnClickListener {
            startActivity(Intent(this, AgregarVehiculoActivity::class.java))
        }

        // Fase 3 (Lote 3.9)
        binding.btnRegistrarPlaca.setOnClickListener {
            startActivity(Intent(this, PlacaActivity::class.java))
        }
    }

    /** Se recarga cada vez que la pantalla vuelve a verse, por ejemplo después de agregar uno. */
    override fun onResume() {
        super.onResume()
        cargarVehiculos()
    }

    // ---------------------------------------------------------------- Lote C.4 · Lista

    @SuppressLint("NotifyDataSetChanged") // D4.10: se acepta como lo plantea la lección
    private fun cargarVehiculos() {
        // Lote 5.6: sólo con sesión y con el UID de la cuenta actual
        val uid = AuthRepository.uidActual()
        if (uid == null) {
            binding.tvSinVehiculos.visibility = View.VISIBLE
            return
        }

        binding.pbCargando.visibility = View.VISIBLE
        binding.tvSinVehiculos.visibility = View.GONE

        // D5.7: la lista llega después, a una de estas dos funciones
        VehiculoRepository.listar(
            uid,
            alRecibir = { lista ->
                binding.pbCargando.visibility = View.GONE
                vehiculos.clear()
                vehiculos.addAll(lista)
                adaptador.notifyDataSetChanged()
                binding.tvSinVehiculos.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
            },
            alFallar = { error ->
                binding.pbCargando.visibility = View.GONE
                binding.tvSinVehiculos.visibility = if (vehiculos.isEmpty()) View.VISIBLE else View.GONE
                // Sin red o con permiso denegado se avisa; la app no se cierra
                Snackbar.make(
                    binding.root, mensajeDeError(error, R.string.msg_error_vehiculos), Snackbar.LENGTH_LONG
                ).show()
            }
        )
    }

    /** Tocar una tarjeta la marca como principal y desmarca las demás en una sola escritura. */
    private fun marcarPrincipal(vehiculo: Vehiculo) {
        if (vehiculo.principal) return // Ya lo es
        val uid = AuthRepository.uidActual() ?: return

        VehiculoRepository.marcarPrincipal(uid, vehiculo.placa, vehiculos) { guardado ->
            if (!guardado) {
                Snackbar.make(binding.root, R.string.msg_error_vehiculo, Snackbar.LENGTH_LONG).show()
                return@marcarPrincipal
            }
            Snackbar.make(
                binding.root, getString(R.string.msg_vehiculo_principal, vehiculo.placa), Snackbar.LENGTH_SHORT
            ).show()
            cargarVehiculos()
        }
    }

    // ---------------------------------------------------------------- Lote 2.4 · Eliminar

    /** D2.7: AlertDialog de AppCompat. Sólo el botón positivo elimina. */
    private fun confirmarEliminacion(vehiculo: Vehiculo) {
        AlertDialog.Builder(this)
            .setTitle(R.string.dlg_eliminar_vehiculo_titulo)
            .setMessage(getString(R.string.dlg_eliminar_vehiculo_mensaje, vehiculo.placa))
            .setPositiveButton(R.string.accion_si) { _, _ -> eliminarVehiculo(vehiculo) }
            .setNegativeButton(R.string.accion_no, null)
            .show()
    }

    /**
     * Lote C.4 · Lo borra de la base. DESHACER lo vuelve a guardar tal como estaba, incluido si era
     * el principal.
     */
    private fun eliminarVehiculo(vehiculo: Vehiculo) {
        val uid = AuthRepository.uidActual() ?: return

        VehiculoRepository.eliminar(uid, vehiculo.placa) { eliminado ->
            if (!eliminado) {
                Snackbar.make(binding.root, R.string.msg_error_vehiculo, Snackbar.LENGTH_LONG).show()
                return@eliminar
            }
            cargarVehiculos()

            // D2.2: binding.root como vista
            Snackbar.make(binding.root, R.string.msg_vehiculo_eliminado, Snackbar.LENGTH_LONG)
                .setAction(R.string.accion_deshacer) { restaurarVehiculo(uid, vehiculo) }
                .setActionTextColor(ContextCompat.getColor(this, R.color.blue_action))
                .show()
        }
    }

    private fun restaurarVehiculo(uid: String, vehiculo: Vehiculo) {
        VehiculoRepository.guardar(uid, vehiculo) { guardado ->
            if (!guardado) {
                Snackbar.make(binding.root, R.string.msg_error_vehiculo, Snackbar.LENGTH_LONG).show()
            }
            cargarVehiculos()
        }
    }
}
