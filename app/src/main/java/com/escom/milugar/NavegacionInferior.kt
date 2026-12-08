package com.escom.milugar

import android.content.Intent
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.data.AuthRepository
import com.escom.milugar.data.SeleccionPagerAdapter
import com.escom.milugar.databinding.BarraInferiorBinding
import com.escom.milugar.util.Extras

/**
 * Configura la barra inferior que comparten las pantallas post-login (BottomAppBar con FAB desde
 * el Lote 4.2), para no repetir el mismo código en cada Activity.
 *
 * @param raiz binding.root de la pantalla. barra_inferior.xml usa <merge>, así que sus vistas se
 *        buscan dentro de la raíz con BarraInferiorBinding.bind().
 * @param itemActual destino de la pantalla actual (R.id.nav_inicio, R.id.nav_mapa, ...)
 * @param esPantallaPrincipal false en pantallas internas de una sección (Selección, Confirmación):
 *        así, tocar su destino regresa a la pantalla principal de la sección.
 * @param alPulsarFab qué hace el FAB. Si es null, abre la selección de lugar para apartar.
 */
fun AppCompatActivity.configurarNavegacionInferior(
    raiz: View,
    itemActual: Int,
    esPantallaPrincipal: Boolean = true,
    alPulsarFab: (() -> Unit)? = null
) {
    val barra = BarraInferiorBinding.bind(raiz)

    barra.babInferior.setOnMenuItemClickListener { item ->
        if (item.itemId == itemActual && esPantallaPrincipal) {
            return@setOnMenuItemClickListener true // Ya está en esa pantalla
        }

        val destino = when (item.itemId) {
            R.id.nav_inicio -> MenuPrincipalActivity::class.java
            R.id.nav_mapa -> MapaActivity::class.java
            R.id.nav_vehiculos -> VehiculosActivity::class.java
            else -> PerfilActivity::class.java
        }
        abrirSinDuplicar(destino)
        true
    }

    // La acción principal de la app: apartar un lugar
    barra.fabApartar.setOnClickListener {
        if (alPulsarFab != null) alPulsarFab() else abrirSinDuplicar(SeleccionLugarActivity::class.java)
    }
}

/** Fase 4: «Mis reservaciones» abre la selección de lugar directo en la pestaña Mis reservas. */
fun AppCompatActivity.abrirMisReservas() {
    val intent = Intent(this, SeleccionLugarActivity::class.java)
    intent.putExtra(Extras.PESTANA, SeleccionPagerAdapter.PESTANA_MIS_RESERVAS)
    startActivity(intent)
}

/** Si la pantalla ya está abierta se regresa a ella, en lugar de apilar otra copia. */
private fun AppCompatActivity.abrirSinDuplicar(destino: Class<*>) {
    val intent = Intent(this, destino)
    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
    startActivity(intent)
}

fun AppCompatActivity.mostrarProximamente() {
    Toast.makeText(this, R.string.proximamente, Toast.LENGTH_SHORT).show()
}

/**
 * Pregunta antes de cerrar sesión (Lote 2.4). La usan Perfil y el menú de opciones del menú
 * principal, para que las dos salidas se comporten igual. D2.7: AlertDialog de AppCompat.
 */
fun AppCompatActivity.confirmarCerrarSesion() {
    AlertDialog.Builder(this)
        .setTitle(R.string.dlg_cerrar_sesion_titulo)
        .setMessage(R.string.dlg_cerrar_sesion_mensaje)
        .setPositiveButton(R.string.accion_si) { _, _ -> cerrarSesion() }
        .setNegativeButton(R.string.accion_no, null)
        .show()
}

/**
 * Cierra la sesión de Firebase (Lote 5.2), regresa a Login y limpia el back stack, para que
 * "atrás" no regrese a la sesión cerrada. La usan el perfil, el menú de opciones y el drawer.
 */
fun AppCompatActivity.cerrarSesion() {
    AuthRepository.cerrarSesion()
    val intent = Intent(this, LoginActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    startActivity(intent)
}
