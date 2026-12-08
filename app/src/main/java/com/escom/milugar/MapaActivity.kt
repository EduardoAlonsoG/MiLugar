package com.escom.milugar

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.data.OcupacionRepository
import com.escom.milugar.databinding.ActivityMapaBinding
import com.escom.milugar.ui.DibujoCampus
import com.escom.milugar.util.mensajeDeError
import java.util.Calendar

/**
 * Mapa del estacionamiento (sin Google Maps).
 *
 * Desde el Lote C.17 es una vista previa del campus: el mismo dibujo de MapaCampusActivity, armado
 * por DibujoCampus en modo informativo (sin acción al tocar). Cada estacionamiento muestra cuántos
 * cajones tiene libres hoy a la hora actual. Se aparta con «Seleccionar lugar».
 * Sustituye a la cuadrícula TableLayout de la Fase 1, que mostraba sólo A-01 a A-09 (Lote C.14).
 *
 * Fase 2 · Lote 2.2: está instrumentada con los callbacks del ciclo de vida. Cada uno escribe
 * una línea en Logcat con la etiqueta CicloVida. Ningún callback se llama a mano (D2.1).
 */
class MapaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMapaBinding
    private lateinit var dibujo: DibujoCampus

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.d(TAG, "onCreate")

        setSupportActionBar(binding.tbMapa)
        configurarNavegacionInferior(binding.root, R.id.nav_mapa)

        // Sin acción al tocar: aquí el mapa sólo informa
        dibujo = DibujoCampus(binding.mapa, null)
        dibujo.alReintentar = { cargarDisponibilidad() }
        cargarDisponibilidad()

        // La selección real ocurre en la siguiente pantalla
        binding.btnSeleccionarLugar.setOnClickListener {
            startActivity(Intent(this, SeleccionLugarActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        // Sólo registra: el mapa es informativo y no guarda ninguna selección
        Log.d(TAG, "onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(TAG, "onStop")
        super.onStop()
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart")
        // Al volver a la pantalla se vuelven a contar los libres, por si cambiaron mientras no se veía
        cargarDisponibilidad()
    }

    override fun onDestroy() {
        Log.d(TAG, "onDestroy")
        super.onDestroy()
    }

    /**
     * Cuenta los libres de cada estacionamiento hoy en el minuto actual, [minuto, minuto + 1), con la
     * misma regla que la lista y el mapa interactivo (OcupacionRepository, una sola fuente de
     * verdad). D5.7: la respuesta llega después; mientras, se ve el progreso.
     */
    private fun cargarDisponibilidad() {
        val ahora = Calendar.getInstance()
        val hoy = getString(
            R.string.formato_fecha,
            ahora.get(Calendar.DAY_OF_MONTH),
            ahora.get(Calendar.MONTH) + 1, // D3.3: en Calendar los meses empiezan en 0
            ahora.get(Calendar.YEAR)
        )
        val minuto = ahora.get(Calendar.HOUR_OF_DAY) * MINUTOS_POR_HORA + ahora.get(Calendar.MINUTE)

        dibujo.mostrarCargando()
        OcupacionRepository.libresPorLote(
            hoy, minuto, minuto + 1,
            alTerminar = { libres, sinAsignar ->
                dibujo.mostrarLibres(libres)
                if (sinAsignar) dibujo.mostrarMensaje(R.string.msg_lotes_sin_asignar) else dibujo.ocultarEstado()
            },
            // Se avisa sin cerrar la app (Lote 5.6) y se ofrece reintentar
            alFallar = { error -> dibujo.mostrarError(mensajeDeError(error, R.string.msg_error_mapa)) }
        )
    }

    companion object {
        private const val TAG = "CicloVida"
        private const val MINUTOS_POR_HORA = 60
    }
}
