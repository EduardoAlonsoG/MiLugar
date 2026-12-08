package com.escom.milugar

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.data.OcupacionRepository
import com.escom.milugar.databinding.ActivityMapaCampusBinding
import com.escom.milugar.model.LoteLayout
import com.escom.milugar.model.Ocupacion
import com.escom.milugar.ui.DibujoCampus
import com.escom.milugar.util.Extras
import com.escom.milugar.util.mensajeDeError

/**
 * Lote C.17 · Mapa interactivo, nivel 1: el campus de ESCOM para elegir estacionamiento.
 *
 * - El dibujo y sus estacionamientos los arma DibujoCampus, el mismo que usa la vista previa de
 *   MapaActivity. Aquí cada estacionamiento con libres responde al toque.
 * - La disponibilidad sale de OcupacionRepository, la misma regla que usa la lista (una sola
 *   fuente de verdad), con la fecha y el horario que eligió la selección.
 * - Al tocar uno se abre DetalleLoteActivity. Si ahí se elige un cajón, el resultado pasa de largo
 *   hasta SeleccionLugarActivity; si no, se vuelven a contar los libres.
 */
class MapaCampusActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMapaCampusBinding
    private lateinit var dibujo: DibujoCampus

    private var fecha = ""
    private var hora = ""
    private var horas = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapaCampusBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbMapaCampus)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        fecha = intent.getStringExtra(Extras.FECHA).orEmpty()
        hora = intent.getStringExtra(Extras.HORA).orEmpty()
        horas = intent.getIntExtra(Extras.HORAS, 0)
        val duracion = resources.getQuantityString(R.plurals.duracion_horas, horas, horas)
        supportActionBar?.subtitle = getString(R.string.formato_fecha_hora_elegida, fecha, hora, duracion)

        dibujo = DibujoCampus(binding.mapa) { lote -> abrirEstacionamiento(lote) }
        dibujo.alReintentar = { cargarDisponibilidad() }

        cargarDisponibilidad()
    }

    /** D5.7: la respuesta llega después; mientras, se ve el progreso. */
    private fun cargarDisponibilidad() {
        val inicio = Ocupacion.minutosDe(hora)
        if (fecha.isEmpty() || inicio < 0) {
            finish() // Sin horario no hay nada que mostrar; la selección pide elegirlo antes
            return
        }
        dibujo.mostrarCargando()

        OcupacionRepository.libresPorLote(
            fecha, inicio, Ocupacion.finDe(inicio, horas),
            alTerminar = { libres, sinAsignar ->
                dibujo.mostrarLibres(libres)
                if (sinAsignar) dibujo.mostrarMensaje(R.string.msg_lotes_sin_asignar) else dibujo.ocultarEstado()
            },
            alFallar = { error -> dibujo.mostrarError(mensajeDeError(error, R.string.msg_error_cajones)) }
        )
    }

    // ---------------------------------------------------------------- Nivel 2

    private fun abrirEstacionamiento(lote: LoteLayout) {
        val intent = Intent(this, DetalleLoteActivity::class.java)
        intent.putExtra(Extras.LOTE, lote.id)
        intent.putExtra(Extras.FECHA, fecha)
        intent.putExtra(Extras.HORA, hora)
        intent.putExtra(Extras.HORAS, horas)
        @Suppress("DEPRECATION") // startActivityForResult es el mecanismo visto en clase
        startActivityForResult(intent, CODIGO_DETALLE)
    }

    /**
     * Si en el detalle se eligió un cajón, se devuelve tal cual a SeleccionLugarActivity. Si se
     * regresó sin elegir, se vuelven a contar los libres: alguien pudo apartar mientras tanto.
     */
    @Deprecated("Se conserva startActivityForResult, que es el mecanismo visto en clase")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != CODIGO_DETALLE) return
        if (resultCode == RESULT_OK && data != null) {
            setResult(RESULT_OK, data)
            finish()
        } else {
            cargarDisponibilidad()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        /** Identifica la respuesta de DetalleLoteActivity en onActivityResult. */
        private const val CODIGO_DETALLE = 3007
    }
}
