package com.escom.milugar

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.escom.milugar.data.AuthRepository
import com.escom.milugar.data.AvisoAdapter
import com.escom.milugar.data.AvisoRepository
import com.escom.milugar.databinding.ActivityNotificacionesBinding
import com.escom.milugar.model.Aviso
import com.escom.milugar.util.mensajeDeError
import com.google.android.material.snackbar.Snackbar

/**
 * Lote C.11 · Historial de avisos de la cuenta, en Firestore: avisos/{id}. Los registran el
 * apartado (C.9) y la cancelación (C.10). Del más reciente al más antiguo, porque así los ordena
 * AvisoRepository.
 *
 * Es el historial dentro de la app; la notificación del sistema del Lote 2.5 sigue igual.
 */
class NotificacionesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificacionesBinding

    private val avisos = mutableListOf<Aviso>()
    private lateinit var adaptador: AvisoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificacionesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbNotificaciones)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Flecha para regresar al menú

        adaptador = AvisoAdapter(avisos)
        binding.rvAvisos.layoutManager = LinearLayoutManager(this)
        binding.rvAvisos.adapter = adaptador

        cargarAvisos()
    }

    @SuppressLint("NotifyDataSetChanged") // D4.10: se acepta como lo plantea la lección
    private fun cargarAvisos() {
        // Lote 5.6: sólo con sesión y con el UID de la cuenta actual
        val uid = AuthRepository.uidActual()
        if (uid == null) {
            binding.tvSinAvisos.visibility = View.VISIBLE
            return
        }

        binding.pbCargando.visibility = View.VISIBLE
        binding.tvSinAvisos.visibility = View.GONE

        // D5.7: la lista llega después, a una de estas dos funciones
        AvisoRepository.misAvisos(
            uid,
            alRecibir = { lista ->
                binding.pbCargando.visibility = View.GONE
                avisos.clear()
                avisos.addAll(lista)
                adaptador.notifyDataSetChanged()
                binding.tvSinAvisos.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
            },
            alFallar = { error ->
                binding.pbCargando.visibility = View.GONE
                binding.tvSinAvisos.visibility = View.VISIBLE
                // Sin red o con permiso denegado se avisa; la app no se cierra
                Snackbar.make(
                    binding.root, mensajeDeError(error, R.string.msg_error_avisos), Snackbar.LENGTH_LONG
                ).show()
            }
        )
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
