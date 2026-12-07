package com.escom.milugar

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.data.OcupacionRepository
import com.escom.milugar.databinding.ActivityMapaBinding
import com.escom.milugar.util.mensajeDeError
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar

/**
 * Mapa del estacionamiento (cuadrícula TableLayout, sin Google Maps).
 *
 * Lote C.14: los nueve puntos son los cajones A-01 a A-09 y se pintan con la ocupación real de hoy
 * a la hora actual. Sigue siendo informativo: se aparta en la selección de lugar.
 *
 * Fase 2 · Lote 2.2: está instrumentada con los callbacks del ciclo de vida. Cada uno escribe
 * una línea en Logcat con la etiqueta CicloVida. Ningún callback se llama a mano (D2.1).
 */
class MapaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMapaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.d(TAG, "onCreate")

        setSupportActionBar(binding.tbMapa)
        configurarNavegacionInferior(binding.root, R.id.nav_mapa)

        pintarLugares()

        // El mapa es informativo; la selección real ocurre en la siguiente pantalla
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
        // Al volver a la pantalla se repintan los estados, por si cambiaron mientras no se veía
        pintarLugares()
    }

    override fun onDestroy() {
        Log.d(TAG, "onDestroy")
        super.onDestroy()
    }

    /**
     * Lote C.14 · Los nueve puntos son los cajones A-01 a A-09. Primero se pintan todos libres y
     * luego, cuando llegan las ocupaciones de hoy (D5.7), se pinta ocupado cada cajón con un bloque
     * que cubra la hora actual (DC.6). Cada punto lleva una descripción con su clave, para que los
     * lectores de pantalla anuncien qué cajón es y si está libre u ocupado.
     */
    private fun pintarLugares() {
        val lugares = listOf(
            binding.vLugar1, binding.vLugar2, binding.vLugar3,
            binding.vLugar4, binding.vLugar5, binding.vLugar6,
            binding.vLugar7, binding.vLugar8, binding.vLugar9
        )
        for (i in lugares.indices) pintar(lugares[i], CAJONES_DEL_MAPA[i], ocupado = false)

        val ahora = Calendar.getInstance()
        val hoy = getString(
            R.string.formato_fecha,
            ahora.get(Calendar.DAY_OF_MONTH),
            ahora.get(Calendar.MONTH) + 1, // D3.3: en Calendar los meses empiezan en 0
            ahora.get(Calendar.YEAR)
        )
        val minuto = ahora.get(Calendar.HOUR_OF_DAY) * MINUTOS_POR_HORA + ahora.get(Calendar.MINUTE)

        OcupacionRepository.delDia(
            hoy,
            alRecibir = { ocupaciones ->
                val porCajon = ocupaciones.associateBy { it.cajon }
                for (i in lugares.indices) {
                    val clave = CAJONES_DEL_MAPA[i]
                    // Ocupado si algún bloque se cruza con este minuto: [minuto, minuto + 1)
                    val ocupado = porCajon[clave]?.estaLibre(minuto, minuto + 1) == false
                    pintar(lugares[i], clave, ocupado)
                }
            },
            alFallar = { error ->
                // Se quedan libres; se avisa sin cerrar la app (Lote 5.6)
                Snackbar.make(
                    binding.root, mensajeDeError(error, R.string.msg_error_mapa), Snackbar.LENGTH_LONG
                ).show()
            }
        )
    }

    private fun pintar(lugar: View, clave: String, ocupado: Boolean) {
        if (ocupado) {
            lugar.setBackgroundResource(R.drawable.dot_ocupado)
            lugar.contentDescription = getString(R.string.desc_lugar_ocupado, clave)
        } else {
            lugar.setBackgroundResource(R.drawable.dot_disponible)
            lugar.contentDescription = getString(R.string.desc_lugar_disponible, clave)
        }
    }

    companion object {
        private const val TAG = "CicloVida"
        private const val MINUTOS_POR_HORA = 60

        /**
         * Lote C.14 · El cajón que representa cada punto, en el orden de vLugar1 a vLugar9:
         * cuadrante izquierdo (A-01 a A-06) y cuadrante derecho (A-07 a A-09). Son claves de
         * Firestore, no texto de la interfaz.
         */
        private val CAJONES_DEL_MAPA = listOf(
            "A-01", "A-02", "A-03",
            "A-04", "A-05", "A-06",
            "A-07", "A-08",
            "A-09"
        )
    }
}
