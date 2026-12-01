package com.escom.milugar

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.escom.milugar.databinding.ActivityConfirmacionBinding
import com.escom.milugar.util.Extras
import com.google.android.material.snackbar.Snackbar

class ConfirmacionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConfirmacionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConfirmacionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbConfirmacion)
        configurarNavegacionInferior(binding.root, R.id.nav_mapa, esPantallaPrincipal = false)

        mostrarDatosReserva()

        binding.btnVolverInicio.setOnClickListener {
            // Cierra Mapa, Selección y Confirmación y regresa al menú que ya existe
            val intent = Intent(this, MenuPrincipalActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
        }

        mostrarReservaConfirmada()
    }

    /** Pinta los datos que llegaron por el Intent, leídos sólo con las claves de Extras (D2.3). */
    private fun mostrarDatosReserva() {
        mostrarExtra(binding.tvValorLugar, Extras.LUGAR)
        mostrarExtra(binding.tvValorFecha, Extras.FECHA)
        mostrarExtra(binding.tvValorHora, Extras.HORA)
        mostrarExtra(binding.tvValorPlaca, Extras.PLACA)
        mostrarExtra(binding.tvValorFolio, Extras.FOLIO)
        agregarDuracion()
        agregarUbicacion()
    }

    /** Lote 4.3: debajo de la clave se agregan el nivel y la zona, que llegan con el modelo Cajon. */
    private fun agregarUbicacion() {
        val lugar = intent.getStringExtra(Extras.LUGAR) ?: return
        val nivel = intent.getIntExtra(Extras.NIVEL, 0)
        val zona = intent.getStringExtra(Extras.ZONA) ?: return
        if (nivel > 0) {
            val ubicacion = getString(R.string.formato_ubicacion, nivel, zona)
            binding.tvValorLugar.text = getString(R.string.formato_lugar_ubicacion, lugar, ubicacion)
        }
    }

    /** Lote 3.3: a la hora de entrada se le agrega la duración, «07 : 05 · 2 horas». */
    private fun agregarDuracion() {
        val hora = intent.getStringExtra(Extras.HORA) ?: return
        val horas = intent.getIntExtra(Extras.HORAS, 0)
        if (horas > 0) {
            val duracion = resources.getQuantityString(R.plurals.duracion_horas, horas, horas)
            binding.tvValorHora.text = getString(R.string.formato_horario, hora, duracion)
        }
    }

    /**
     * Si el extra llega nulo se muestra un guion y se registra un aviso, para que el dato
     * faltante se note en pantalla y en Logcat en lugar de pasar desapercibido.
     */
    private fun mostrarExtra(vista: TextView, clave: String) {
        val valor = intent.getStringExtra(clave)
        if (valor == null) {
            Log.w(TAG, "No llegó el extra $clave")
            vista.setText(R.string.valor_faltante)
        } else {
            vista.text = valor
        }
    }

    private fun mostrarReservaConfirmada() {
        // D2.2: binding.root como vista. La acción OK sólo cierra el mensaje
        Snackbar.make(binding.root, R.string.msg_reserva_ok, Snackbar.LENGTH_LONG)
            .setAction(R.string.accion_ok) { }
            .setActionTextColor(ContextCompat.getColor(this, R.color.blue_action))
            .show()
    }

    companion object {
        private const val TAG = "ConfirmacionActivity"
    }
}
