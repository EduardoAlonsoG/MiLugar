package com.escom.milugar

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.databinding.ActivityMapaBinding

/**
 * Mapa informativo del estacionamiento (cuadrícula TableLayout, sin Google Maps).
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
        // Sólo registra: el mapa es informativo y no guarda ninguna selección (pendiente #4)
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
     * Asigna a cada lugar del mapa el drawable que corresponde a su estado, y una descripción
     * para que los lectores de pantalla anuncien si está disponible, ocupado o seleccionado.
     */
    private fun pintarLugares() {
        val lugares = listOf(
            binding.vLugar1, binding.vLugar2, binding.vLugar3,
            binding.vLugar4, binding.vLugar5, binding.vLugar6,
            binding.vLugar7, binding.vLugar8, binding.vLugar9
        )

        for (i in lugares.indices) {
            when (ESTADOS_LUGARES[i]) {
                OCUPADO -> {
                    lugares[i].setBackgroundResource(R.drawable.dot_ocupado)
                    lugares[i].contentDescription = getString(R.string.desc_lugar_ocupado)
                }
                SELECCIONADO -> {
                    lugares[i].setBackgroundResource(R.drawable.dot_seleccionado)
                    lugares[i].contentDescription = getString(R.string.desc_lugar_seleccionado)
                }
                else -> {
                    lugares[i].setBackgroundResource(R.drawable.dot_disponible)
                    lugares[i].contentDescription = getString(R.string.desc_lugar_disponible)
                }
            }
        }
    }

    companion object {
        private const val TAG = "CicloVida"

        private const val DISPONIBLE = 0
        private const val OCUPADO = 1
        private const val SELECCIONADO = 2

        /**
         * Estado de los nueve lugares, en el orden de vLugar1 a vLugar9:
         * cuadrante izquierdo (verde, verde, rojo / azul, verde, verde) y
         * cuadrante derecho (verde, rojo / verde). Datos estáticos hasta la Fase 5.
         */
        private val ESTADOS_LUGARES = intArrayOf(
            DISPONIBLE, DISPONIBLE, OCUPADO,
            SELECCIONADO, DISPONIBLE, DISPONIBLE,
            DISPONIBLE, OCUPADO,
            DISPONIBLE
        )
    }
}
