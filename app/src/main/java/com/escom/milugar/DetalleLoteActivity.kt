package com.escom.milugar

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.escom.milugar.data.CajonRepository
import com.escom.milugar.data.OcupacionRepository
import com.escom.milugar.databinding.ActivityDetalleLoteBinding
import com.escom.milugar.model.Cajon
import com.escom.milugar.model.FilaCajones
import com.escom.milugar.model.GeometriaCampus
import com.escom.milugar.model.LoteLayout
import com.escom.milugar.model.Ocupacion
import com.escom.milugar.model.Orientacion
import com.escom.milugar.util.Extras
import com.escom.milugar.util.mensajeDeError
import com.google.android.material.snackbar.Snackbar

/**
 * Lote C.17 · Mapa interactivo, nivel 2: los cajones de un estacionamiento.
 *
 * - El dibujo se arma en código con vistas (DC.12), a partir de las filas de GeometriaCampus y de
 *   los cajones que lleguen de Firestore, repartidos por clave con LoteLayout.repartir().
 * - Libre: contorno verde, se puede tocar. Ocupado: relleno rojo y clave tachada, sólo informa.
 *   Elegido: relleno azul. La disponibilidad sale de OcupacionRepository, igual que la lista.
 * - «Continuar» revisa otra vez que el cajón siga libre y lo devuelve a MapaCampusActivity, que lo
 *   pasa a SeleccionLugarActivity con los mismos Extras que usa la confirmación.
 */
class DetalleLoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetalleLoteBinding
    private lateinit var lote: LoteLayout

    private var fecha = ""
    private var horas = 0
    private var inicio = -1
    private var fin = -1

    /** El cajón elegido y la celda de cada cajón libre, para mover la selección. */
    private var elegido: Cajon? = null
    private val celdas = mutableMapOf<String, TextView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetalleLoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val encontrado = GeometriaCampus.lote(intent.getStringExtra(Extras.LOTE).orEmpty())
        fecha = intent.getStringExtra(Extras.FECHA).orEmpty()
        val hora = intent.getStringExtra(Extras.HORA).orEmpty()
        horas = intent.getIntExtra(Extras.HORAS, 0)
        inicio = Ocupacion.minutosDe(hora)
        if (encontrado == null || fecha.isEmpty() || inicio < 0) {
            finish()
            return
        }
        lote = encontrado
        fin = Ocupacion.finDe(inicio, horas)

        setSupportActionBar(binding.tbDetalleLote)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Regresa al campus sin elegir nada
        supportActionBar?.title = getString(lote.nombre)
        val duracion = resources.getQuantityString(R.plurals.duracion_horas, horas, horas)
        supportActionBar?.subtitle = getString(R.string.formato_fecha_hora_elegida, fecha, hora, duracion)

        binding.vLeyendaElegido.isSelected = true
        binding.btnContinuar.setOnClickListener { continuar() }
        binding.btnReintentar.setOnClickListener { cargarCajones() }

        cargarCajones()
    }

    // ---------------------------------------------------------------- Carga

    private fun cargarCajones() {
        mostrarEstado(R.string.msg_cargando_disponibilidad, cargando = true)
        quitarSeleccion()

        CajonRepository.delLote(
            lote.id,
            alRecibir = { cajones ->
                OcupacionRepository.marcarDisponibles(
                    cajones, fecha, inicio, fin,
                    alTerminar = { marcados -> dibujar(marcados) },
                    alFallar = { error -> mostrarError(error) }
                )
            },
            alFallar = { error -> mostrarError(error) }
        )
    }

    private fun mostrarEstado(mensaje: Int, cargando: Boolean) {
        binding.llEstado.visibility = View.VISIBLE
        binding.pbCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        binding.btnReintentar.visibility = View.GONE
        binding.tvEstado.setText(mensaje)
    }

    /** Sin red o con permiso denegado se avisa y se ofrece reintentar; la app no se cierra. */
    private fun mostrarError(error: Exception) {
        binding.llFilas.removeAllViews()
        mostrarEstado(mensajeDeError(error, R.string.msg_error_cajones), cargando = false)
        binding.btnReintentar.visibility = View.VISIBLE
    }

    // ---------------------------------------------------------------- Dibujo

    /**
     * Una vista por fila, de arriba abajo. Las filas VERTICAL seguidas van lado a lado, como
     * columnas. Después de una fila con pasilloDespues se deja un pasillo rotulado.
     */
    private fun dibujar(cajones: List<Cajon>) {
        binding.llFilas.removeAllViews()
        celdas.clear()
        if (cajones.isEmpty()) {
            mostrarEstado(R.string.msg_lote_sin_cajones, cargando = false)
            return
        }
        binding.llEstado.visibility = View.GONE

        val reparto = lote.repartir(cajones)
        var columnas: LinearLayout? = null
        for ((indice, fila) in lote.filas.withIndex()) {
            val vista = crearFila(fila, reparto[indice])
            if (fila.orientacion == Orientacion.VERTICAL) {
                val grupo = columnas ?: crearContenedor(LinearLayout.HORIZONTAL).also {
                    binding.llFilas.addView(it)
                    columnas = it
                }
                grupo.addView(vista)
                if (fila.pasilloDespues) grupo.addView(crearPasillo(vertical = true))
            } else {
                columnas = null
                binding.llFilas.addView(vista)
                if (fila.pasilloDespues) binding.llFilas.addView(crearPasillo(vertical = false))
            }
        }
    }

    private fun crearContenedor(orientacion: Int): LinearLayout {
        val contenedor = LinearLayout(this)
        contenedor.orientation = orientacion
        return contenedor
    }

    private fun crearFila(fila: FilaCajones, cajones: List<Cajon>): LinearLayout {
        val contenedor = crearContenedor(
            if (fila.orientacion == Orientacion.VERTICAL) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        )
        for (cajon in cajones) contenedor.addView(crearCelda(cajon))
        return contenedor
    }

    /**
     * Un pasillo. Entre filas es una franja rotulada «Pasillo»; entre columnas, sólo un espacio,
     * porque el texto no cabe a lo ancho de la franja.
     */
    private fun crearPasillo(vertical: Boolean): View {
        val grueso = resources.getDimensionPixelSize(R.dimen.alto_pasillo)
        if (vertical) {
            val espacio = View(this)
            espacio.layoutParams = LinearLayout.LayoutParams(grueso, LinearLayout.LayoutParams.MATCH_PARENT)
            return espacio
        }
        val pasillo = TextView(this)
        pasillo.setText(R.string.pasillo)
        pasillo.setTextColor(ContextCompat.getColor(this, R.color.text_muted))
        pasillo.setTextSize(TypedValue.COMPLEX_UNIT_SP, TAMANO_PASILLO_SP)
        pasillo.gravity = Gravity.CENTER
        pasillo.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        pasillo.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, grueso)
        return pasillo
    }

    /**
     * La celda de un cajón. Libre: contorno verde y se puede tocar. Ocupado: relleno rojo y clave
     * tachada, no responde al toque. Las dos se anuncian con su estado en TalkBack.
     */
    private fun crearCelda(cajon: Cajon): TextView {
        val celda = TextView(this)
        val tamano = resources.getDimensionPixelSize(R.dimen.tamano_cajon)
        val margen = resources.getDimensionPixelSize(R.dimen.margen_cajon)
        val parametros = LinearLayout.LayoutParams(tamano, tamano)
        parametros.setMargins(margen, margen, margen, margen)
        celda.layoutParams = parametros
        celda.gravity = Gravity.CENTER
        celda.text = cajon.clave
        celda.setTextSize(TypedValue.COMPLEX_UNIT_SP, TAMANO_CELDA_SP)
        celda.setTypeface(celda.typeface, android.graphics.Typeface.BOLD)

        if (cajon.disponible) {
            celda.setBackgroundResource(R.drawable.bg_cajon_libre)
            celda.setTextColor(ContextCompat.getColorStateList(this, R.color.texto_cajon))
            celda.contentDescription = getString(R.string.desc_lugar_disponible, cajon.clave)
            celda.setOnClickListener { elegir(cajon) }
            celdas[cajon.clave] = celda
        } else {
            celda.setBackgroundResource(R.drawable.bg_cajon_ocupado)
            celda.setTextColor(ContextCompat.getColor(this, R.color.white))
            celda.paintFlags = celda.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            celda.contentDescription = getString(R.string.desc_lugar_ocupado, cajon.clave)
            celda.isFocusable = true // TalkBack lo lee, pero tocarlo no hace nada
        }
        return celda
    }

    // ---------------------------------------------------------------- Selección

    /** Toca un cajón libre: queda elegido y se habilita «Continuar». Se puede cambiar de cajón. */
    private fun elegir(cajon: Cajon) {
        elegido?.let { anterior ->
            celdas[anterior.clave]?.let { celda ->
                celda.isSelected = false
                celda.contentDescription = getString(R.string.desc_lugar_disponible, anterior.clave)
            }
        }
        elegido = cajon
        celdas[cajon.clave]?.let { celda ->
            celda.isSelected = true
            celda.contentDescription = getString(R.string.desc_lugar_elegido, cajon.clave)
        }
        binding.tvSeleccion.text = getString(R.string.msg_cajon_seleccionado, cajon.clave)
        habilitarContinuar(true)
    }

    private fun quitarSeleccion() {
        elegido = null
        binding.tvSeleccion.setText(R.string.msg_toca_cajon_libre)
        habilitarContinuar(false)
    }

    private fun habilitarContinuar(habilitado: Boolean) {
        binding.btnContinuar.isEnabled = habilitado
        binding.btnContinuar.alpha = if (habilitado) 1f else OPACIDAD_DESHABILITADO
    }

    /**
     * Revisa otra vez, con la misma regla, que el cajón siga libre: alguien pudo apartarlo mientras
     * se veía el mapa. Si sigue libre, se devuelve; si no, se avisa y se redibuja el estacionamiento.
     * El apartado final lo protege además la transacción del Lote C.9.
     */
    private fun continuar() {
        val cajon = elegido ?: return
        habilitarContinuar(false) // Evita dos revisiones seguidas mientras responde

        OcupacionRepository.marcarDisponibles(
            listOf(cajon), fecha, inicio, fin,
            alTerminar = { revisados ->
                if (revisados.first().disponible) {
                    devolver(cajon)
                } else {
                    Snackbar.make(binding.root, R.string.msg_lugar_recien_ocupado, Snackbar.LENGTH_LONG).show()
                    cargarCajones()
                }
            },
            alFallar = { error ->
                habilitarContinuar(true)
                Snackbar.make(
                    binding.root, mensajeDeError(error, R.string.msg_error_cajones), Snackbar.LENGTH_LONG
                ).show()
            }
        )
    }

    /** Los mismos datos del cajón que viajan a la confirmación (D2.3). */
    private fun devolver(cajon: Cajon) {
        val resultado = Intent()
        resultado.putExtra(Extras.LUGAR, cajon.clave)
        resultado.putExtra(Extras.NIVEL, cajon.nivel)
        resultado.putExtra(Extras.ZONA, cajon.zona)
        resultado.putExtra(Extras.LOTE, cajon.lote)
        setResult(RESULT_OK, resultado)
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val TAMANO_CELDA_SP = 11f
        private const val TAMANO_PASILLO_SP = 10f

        /** El fondo de los botones no tiene estado deshabilitado: se atenúa con la opacidad. */
        const val OPACIDAD_DESHABILITADO = 0.5f
    }
}
