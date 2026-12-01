package com.escom.milugar

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.data.AuthRepository
import com.escom.milugar.databinding.ActivityPerfilBinding
import com.escom.milugar.util.mensajeDeError
import com.google.android.material.snackbar.Snackbar

class PerfilActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPerfilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarNavegacionInferior(binding.root, R.id.nav_perfil)
        cargarPerfil()

        // Pantallas aún no diseñadas en Figma (sección 10)
        binding.rlEditarPerfil.setOnClickListener { mostrarProximamente() }
        binding.rlCambiarPassword.setOnClickListener { mostrarProximamente() }
        // Fase 4: Mis reservaciones es la pestaña «Mis reservas» de la selección de lugar
        binding.rlReservaciones.setOnClickListener { abrirMisReservas() }

        // Fase 3 (Lote 3.9)
        binding.rlCalificar.setOnClickListener {
            startActivity(Intent(this, CalificacionActivity::class.java))
        }

        binding.rlCerrarSesion.setOnClickListener { confirmarCerrarSesion() }
    }

    /**
     * Lote 5.3 · Lee el perfil de usuarios/{uid}. Lote 5.6: la lectura sólo ocurre con sesión
     * iniciada y con el UID de la cuenta actual; un permiso denegado se avisa sin cerrar la app.
     */
    private fun cargarPerfil() {
        val uid = AuthRepository.uidActual()
        if (uid == null) {
            Snackbar.make(binding.root, R.string.msg_sin_sesion, Snackbar.LENGTH_LONG).show()
            return
        }

        // D5.7: el perfil llega después; mientras tanto se ve el correo de la sesión
        binding.tvCorreo.text = AuthRepository.auth.currentUser?.email.orEmpty()

        AuthRepository.leerPerfil(
            uid,
            alRecibir = { perfil ->
                if (perfil.nombre.isNotEmpty()) binding.tvNombre.text = perfil.nombre
                if (perfil.correo.isNotEmpty()) binding.tvCorreo.text = perfil.correo
            },
            alFallar = { error ->
                Snackbar.make(
                    binding.root, mensajeDeError(error, R.string.msg_error_perfil), Snackbar.LENGTH_LONG
                ).show()
            }
        )
    }
}
