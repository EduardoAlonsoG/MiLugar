package com.escom.milugar

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.escom.milugar.databinding.ActivityMenuPrincipalBinding

class MenuPrincipalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMenuPrincipalBinding

    /**
     * D4.9 · Con el drawer abierto, «atrás» lo cierra en lugar de salir. Sólo está activo mientras
     * el panel está abierto. Ver D4.11: con targetSdk 36 o mayor el sistema ya no llama a
     * onBackPressed(), así que se usa el OnBackPressedDispatcher.
     */
    private val cerrarDrawerAlRegresar = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            binding.dlMenu.closeDrawer(GravityCompat.START)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuPrincipalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // El tema es NoActionBar: el Toolbar hace de barra superior para el options menu
        // y para el icono del drawer (D0.5)
        setSupportActionBar(binding.tbMenu)

        configurarNavegacionInferior(binding.root, R.id.nav_inicio)
        configurarDrawer()

        binding.rlMapa.setOnClickListener {
            startActivity(Intent(this, MapaActivity::class.java))
        }
        binding.rlVehiculos.setOnClickListener {
            startActivity(Intent(this, VehiculosActivity::class.java))
        }
        // Fase 3 (Lote 3.9)
        binding.rlReglamento.setOnClickListener {
            startActivity(Intent(this, ReglamentoActivity::class.java))
        }
        binding.rlTutorial.setOnClickListener {
            startActivity(Intent(this, TutorialActivity::class.java))
        }
        // Fase 4: Mis reservaciones es la pestaña «Mis reservas» de la selección de lugar
        binding.rlReservaciones.setOnClickListener { abrirMisReservas() }
        // Pantallas aún no diseñadas en Figma (sección 10)
        binding.rlNotificaciones.setOnClickListener { mostrarProximamente() }
        binding.rlContactanos.setOnClickListener { mostrarProximamente() }
    }

    // ---------------------------------------------------------------- Lote 4.7 · Drawer

    private fun configurarDrawer() {
        // Icono de tres rayas en la Toolbar, enlazado con el drawer
        val icono = ActionBarDrawerToggle(
            this, binding.dlMenu, binding.tbMenu, R.string.drawer_abrir, R.string.drawer_cerrar
        )
        binding.dlMenu.addDrawerListener(icono)
        icono.syncState()

        // El regreso sólo se intercepta mientras el panel está abierto (D4.9)
        onBackPressedDispatcher.addCallback(this, cerrarDrawerAlRegresar)
        binding.dlMenu.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerOpened(drawerView: View) {
                cerrarDrawerAlRegresar.isEnabled = true
            }

            override fun onDrawerClosed(drawerView: View) {
                cerrarDrawerAlRegresar.isEnabled = false
            }
        })

        binding.nvMenu.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.drawer_mapa -> startActivity(Intent(this, MapaActivity::class.java))
                R.id.drawer_vehiculos -> startActivity(Intent(this, VehiculosActivity::class.java))
                R.id.drawer_perfil -> startActivity(Intent(this, PerfilActivity::class.java))
                R.id.drawer_reservaciones -> abrirMisReservas()
                R.id.drawer_reglamento -> startActivity(Intent(this, ReglamentoActivity::class.java))
                R.id.drawer_tutorial -> startActivity(Intent(this, TutorialActivity::class.java))
                R.id.drawer_contactanos -> mostrarProximamente() // Sin pantalla (sección 10)
                R.id.drawer_cerrar_sesion -> confirmarCerrarSesion() // Diálogo del Lote 2.4
            }
            // D4.9: el panel se cierra solo después de elegir
            binding.dlMenu.closeDrawer(GravityCompat.START)
            true
        }
    }

    // ---------------------------------------------------------------- Menú de opciones

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_principal, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_notificaciones -> {
                // Pantalla Notificaciones aún no diseñada (sección 10)
                mostrarProximamente()
                true
            }
            R.id.action_cerrar_sesion -> {
                confirmarCerrarSesion()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
