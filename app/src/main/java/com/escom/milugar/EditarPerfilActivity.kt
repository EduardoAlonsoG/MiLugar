package com.escom.milugar

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.data.AuthRepository
import com.escom.milugar.databinding.ActivityEditarPerfilBinding
import com.escom.milugar.util.mensajeDeError
import com.google.android.material.snackbar.Snackbar

/**
 * Lote C.2 · Editar nombre, boleta y carrera del perfil en usuarios/{uid} (Realtime Database).
 *
 * El correo se muestra pero no se edita: cambiarlo exige confirmarlo por correo, que queda fuera
 * (sección 1.2 de FASES2.md). Se abre desde el perfil con startActivityForResult; al guardar
 * regresa RESULT_OK y el perfil muestra «Cambios guardados», pendiente desde el Lote 2.1.
 */
class EditarPerfilActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditarPerfilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditarPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbEditarPerfil)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Flecha para regresar al perfil

        // Las mismas carreras que en Crear cuenta (Lote 5.1)
        val carreras = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, resources.getStringArray(R.array.carreras)
        )
        carreras.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spCarrera.adapter = carreras

        binding.btnGuardarPerfil.setOnClickListener { guardar() }
        cargarPerfil()
    }

    /** Prellena el formulario. D5.7: el perfil llega después; mientras, no se puede guardar. */
    private fun cargarPerfil() {
        val uid = AuthRepository.uidActual()
        if (uid == null) {
            Snackbar.make(binding.root, R.string.msg_sin_sesion, Snackbar.LENGTH_LONG).show()
            binding.btnGuardarPerfil.isEnabled = false
            return
        }

        binding.tvCorreo.text = AuthRepository.auth.currentUser?.email.orEmpty()
        binding.btnGuardarPerfil.isEnabled = false

        AuthRepository.leerPerfil(
            uid,
            alRecibir = { perfil ->
                binding.etNombre.setText(perfil.nombre)
                binding.etBoleta.setText(perfil.boleta)
                if (perfil.correo.isNotEmpty()) binding.tvCorreo.text = perfil.correo
                val posicion = resources.getStringArray(R.array.carreras).indexOf(perfil.carrera)
                if (posicion >= 0) binding.spCarrera.setSelection(posicion)
                binding.btnGuardarPerfil.isEnabled = true
            },
            alFallar = { error ->
                Snackbar.make(
                    binding.root, mensajeDeError(error, R.string.msg_error_perfil), Snackbar.LENGTH_LONG
                ).show()
            }
        )
    }

    private fun guardar() {
        val nombre = binding.etNombre.text.toString().trim()
        val boleta = binding.etBoleta.text.toString().trim()
        val carrera = binding.spCarrera.selectedItem?.toString().orEmpty()

        if (nombre.isEmpty() || boleta.isEmpty()) {
            Snackbar.make(binding.root, R.string.msg_registro_campos_vacios, Snackbar.LENGTH_SHORT).show()
            return
        }

        val uid = AuthRepository.uidActual() ?: return
        binding.btnGuardarPerfil.isEnabled = false // Evita guardar dos veces mientras responde
        AuthRepository.actualizarDatos(uid, nombre, boleta, carrera) { guardado ->
            if (!guardado) {
                binding.btnGuardarPerfil.isEnabled = true
                Snackbar.make(binding.root, R.string.msg_error_guardar_perfil, Snackbar.LENGTH_LONG).show()
                return@actualizarDatos
            }
            // El perfil muestra «Cambios guardados» al recibir RESULT_OK
            setResult(RESULT_OK)
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
