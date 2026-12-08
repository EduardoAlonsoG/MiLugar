package com.escom.milugar

import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.escom.milugar.data.CajonRepository
import com.escom.milugar.data.OcupacionRepository
import com.escom.milugar.databinding.ActivityMapaCampusBinding
import com.escom.milugar.model.Ancla
import com.escom.milugar.model.EstiloEtiqueta
import com.escom.milugar.model.EtiquetaCampus
import com.escom.milugar.model.GeometriaCampus
import com.escom.milugar.model.LoteLayout
import com.escom.milugar.model.Ocupacion
import com.escom.milugar.util.Extras
import com.escom.milugar.util.mensajeDeError

/**
 * Lote C.17 · Mapa interactivo, nivel 1: el campus de ESCOM con sus cuatro estacionamientos.
 *
 * - El dibujo es un VectorDrawable (mapa_campus). Encima, en flMapa, se colocan los textos y un
 *   área táctil por estacionamiento, con las coordenadas del viewBox de GeometriaCampus pasadas a
 *   píxeles con la misma escala que el dibujo, así que coinciden con cualquier zoom.
 * - Cada estacionamiento muestra cuántos cajones tiene libres en el horario elegido. Sin libres
 *   queda deshabilitado y en gris. La disponibilidad sale de OcupacionRepository, la misma regla
 *   que usa la lista (una sola fuente de verdad).
 * - Al tocar uno se abre DetalleLoteActivity. Si ahí se elige un cajón, el resultado pasa de largo
 *   hasta SeleccionLugarActivity; si no, se vuelven a contar los libres.
 *
 * Recibe la fecha, la hora y la duración en los Extras, igual que la confirmación.
 */
class MapaCampusActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMapaCampusBinding

    private var fecha = ""
    private var hora = ""
    private var horas = 0

    /** Posición en NIVELES_ZOOM. 0 = el campus completo a lo ancho de la pantalla. */
    private var zoom = 0

    /** Ancho en píxeles del mapa con zoom 0. Se conoce hasta que la pantalla se acomoda. */
    private var anchoBase = 0

    /** Las vistas que se crean en código, para reacomodarlas al cambiar el zoom. */
    private val areas = mutableMapOf<String, View>()
    private val rotulos = mutableMapOf<String, TextView>()
    private val etiquetas = mutableListOf<Pair<EtiquetaCampus, TextView>>()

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

        crearEtiquetas()
        crearEstacionamientos()

        binding.btnAcercar.setOnClickListener { cambiarZoom(1) }
        binding.btnAlejar.setOnClickListener { cambiarZoom(-1) }
        binding.btnReintentar.setOnClickListener { cargarDisponibilidad() }

        // El ancho disponible se conoce hasta que la pantalla se acomoda por primera vez
        binding.svMapa.post {
            anchoBase = binding.svMapa.width
            acomodar()
        }

        cargarDisponibilidad()
    }

    // ---------------------------------------------------------------- Vistas sobre el dibujo

    /** Los textos del SVG, que el VectorDrawable no puede dibujar. */
    private fun crearEtiquetas() {
        for (etiqueta in GeometriaCampus.ETIQUETAS) {
            val vista = TextView(this)
            vista.setText(etiqueta.texto)
            vista.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            when (etiqueta.estilo) {
                EstiloEtiqueta.EDIFICIO -> {
                    // Blanco con sombra oscura, como el contorno que trae el SVG
                    vista.setTextColor(ContextCompat.getColor(this, R.color.white))
                    vista.setShadowLayer(SOMBRA_ETIQUETA, 0f, 0f, ContextCompat.getColor(this, R.color.black))
                    vista.setTypeface(vista.typeface, android.graphics.Typeface.BOLD)
                }
                EstiloEtiqueta.ZONA -> {
                    vista.setTextColor(ContextCompat.getColor(this, R.color.text_muted))
                    vista.setTypeface(vista.typeface, android.graphics.Typeface.BOLD)
                }
                EstiloEtiqueta.DESCRIPCION ->
                    vista.setTextColor(ContextCompat.getColor(this, R.color.text_muted))
            }
            if (etiqueta.girada) vista.rotation = ROTACION_ETIQUETA
            binding.flMapa.addView(vista)
            etiquetas.add(etiqueta to vista)
        }
    }

    /**
     * Por estacionamiento, un área táctil del tamaño de su rect.lote-hit y un rótulo con el nombre
     * y los libres, centrado sobre ella. Empiezan deshabilitados hasta que llega la disponibilidad.
     */
    private fun crearEstacionamientos() {
        for (lote in GeometriaCampus.LOTES) {
            val area = View(this)
            area.setBackgroundResource(R.drawable.bg_lote_mapa)
            area.isFocusable = true
            area.setOnClickListener { abrirEstacionamiento(lote) }

            val rotulo = TextView(this)
            rotulo.setBackgroundResource(R.drawable.bg_chip_lote)
            rotulo.setTextColor(ContextCompat.getColor(this, R.color.white))
            rotulo.setTypeface(rotulo.typeface, android.graphics.Typeface.BOLD)
            rotulo.gravity = Gravity.CENTER
            val relleno = resources.getDimensionPixelSize(R.dimen.padding_chip)
            rotulo.setPadding(relleno * 2, relleno, relleno * 2, relleno)
            // El área ya lo anuncia con su contentDescription; el rótulo no se repite
            rotulo.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            rotulo.setOnClickListener { abrirEstacionamiento(lote) }

            binding.flMapa.addView(area)
            binding.flMapa.addView(rotulo)
            areas[lote.id] = area
            rotulos[lote.id] = rotulo
            mostrarLibres(lote, 0)
        }
    }

    private fun cambiarZoom(paso: Int) {
        zoom = (zoom + paso).coerceIn(0, NIVELES_ZOOM.size - 1)
        acomodar()
    }

    /** En el zoom mínimo no se puede alejar y en el máximo no se puede acercar. */
    private fun actualizarBotonesZoom() {
        val puedeAlejar = zoom > 0
        val puedeAcercar = zoom < NIVELES_ZOOM.size - 1
        binding.btnAlejar.isEnabled = puedeAlejar
        binding.btnAlejar.alpha = if (puedeAlejar) 1f else DetalleLoteActivity.OPACIDAD_DESHABILITADO
        binding.btnAcercar.isEnabled = puedeAcercar
        binding.btnAcercar.alpha = if (puedeAcercar) 1f else DetalleLoteActivity.OPACIDAD_DESHABILITADO
    }

    /**
     * Pasa el viewBox a píxeles con la escala del zoom actual y coloca el dibujo, los textos y los
     * estacionamientos. Al usar la misma escala para todo, las áreas caen siempre sobre el dibujo.
     */
    private fun acomodar() {
        if (anchoBase == 0) return
        actualizarBotonesZoom()

        val escala = anchoBase * NIVELES_ZOOM[zoom] / GeometriaCampus.ANCHO_VIEWBOX
        val ancho = (GeometriaCampus.ANCHO_VIEWBOX * escala).toInt()
        val alto = (GeometriaCampus.ALTO_VIEWBOX * escala).toInt()
        binding.ivCampus.layoutParams = FrameLayout.LayoutParams(ancho, alto)
        binding.flMapa.visibility = View.VISIBLE

        for ((etiqueta, vista) in etiquetas) {
            vista.setTextSize(TypedValue.COMPLEX_UNIT_PX, etiqueta.estilo.tamano * escala)
            colocarEtiqueta(etiqueta, vista, escala)
        }

        for (lote in GeometriaCampus.LOTES) {
            val area = areas[lote.id] ?: continue
            val parametros = FrameLayout.LayoutParams(
                (lote.area.ancho * escala).toInt(), (lote.area.alto * escala).toInt()
            )
            parametros.leftMargin = (lote.area.x * escala).toInt()
            parametros.topMargin = (lote.area.y * escala).toInt()
            area.layoutParams = parametros

            // El rótulo se lee igual con cualquier zoom; crece un poco al acercar
            val rotulo = rotulos[lote.id] ?: continue
            rotulo.setTextSize(TypedValue.COMPLEX_UNIT_SP, TAMANO_ROTULO_SP + zoom * PASO_ROTULO_SP)
            val centroX = (lote.area.x + lote.area.ancho / 2) * escala
            val centroY = (lote.area.y + lote.area.alto / 2) * escala
            centrarEn(rotulo, centroX, centroY)
        }
    }

    /**
     * (x, y) es la línea base del texto, como en el SVG; según el ancla, x es el inicio, el centro o
     * el final. Los textos girados se acomodan por su centro y luego se giran sobre él.
     */
    private fun colocarEtiqueta(etiqueta: EtiquetaCampus, vista: TextView, escala: Float) {
        vista.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        val ancho = vista.measuredWidth
        val alto = vista.measuredHeight
        val x = etiqueta.x * escala
        val y = etiqueta.y * escala
        // Del borde de arriba de la vista a la línea base del texto
        val aBase = -vista.paint.fontMetrics.top

        val parametros = FrameLayout.LayoutParams(ancho, alto)
        if (etiqueta.girada) {
            // Girado -90° sobre (x, y): el centro del texto queda un poco a la izquierda de x
            val centroX = x - (aBase - alto / 2f)
            parametros.leftMargin = (centroX - ancho / 2f).toInt()
            parametros.topMargin = (y - alto / 2f).toInt()
        } else {
            parametros.leftMargin = when (etiqueta.ancla) {
                Ancla.INICIO -> x
                Ancla.CENTRO -> x - ancho / 2f
                Ancla.FIN -> x - ancho
            }.toInt()
            parametros.topMargin = (y - aBase).toInt()
        }
        vista.layoutParams = parametros
    }

    private fun centrarEn(vista: View, x: Float, y: Float) {
        vista.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        val parametros = FrameLayout.LayoutParams(vista.measuredWidth, vista.measuredHeight)
        parametros.leftMargin = (x - vista.measuredWidth / 2f).toInt()
        parametros.topMargin = (y - vista.measuredHeight / 2f).toInt()
        vista.layoutParams = parametros
    }

    // ---------------------------------------------------------------- Disponibilidad

    /**
     * Lee todos los cajones, los marca con la misma regla que la lista y cuenta los libres de cada
     * estacionamiento. D5.7: la respuesta llega después; mientras, se ve el progreso.
     */
    private fun cargarDisponibilidad() {
        val inicio = Ocupacion.minutosDe(hora)
        if (fecha.isEmpty() || inicio < 0) {
            finish() // Sin horario no hay nada que mostrar; la selección pide elegirlo antes
            return
        }
        val fin = Ocupacion.finDe(inicio, horas)
        mostrarEstado(R.string.msg_cargando_disponibilidad, cargando = true)

        CajonRepository.todos(
            alRecibir = { cajones ->
                OcupacionRepository.marcarDisponibles(
                    cajones, fecha, inicio, fin,
                    alTerminar = { marcados ->
                        val libres = marcados.filter { it.disponible }.groupingBy { it.lote }.eachCount()
                        for (lote in GeometriaCampus.LOTES) mostrarLibres(lote, libres[lote.id] ?: 0)
                        if (marcados.isNotEmpty() && marcados.none { GeometriaCampus.lote(it.lote) != null }) {
                            // Hay cajones, pero ninguno dice en qué estacionamiento está
                            mostrarEstado(R.string.msg_lotes_sin_asignar, cargando = false)
                        } else {
                            binding.llEstado.visibility = View.GONE
                        }
                    },
                    alFallar = { error -> mostrarError(error) }
                )
            },
            alFallar = { error -> mostrarError(error) }
        )
    }

    /** Texto, conteo y estado de un estacionamiento. Sin libres queda gris y no responde. */
    private fun mostrarLibres(lote: LoteLayout, libres: Int) {
        val nombre = getString(lote.nombre)
        val conteo = resources.getQuantityString(R.plurals.libres_lote, libres, libres)
        val hayLibres = libres > 0

        rotulos[lote.id]?.let { rotulo ->
            rotulo.text = getString(R.string.formato_lugar_ubicacion, getString(lote.nombreCorto), conteo)
            rotulo.isEnabled = hayLibres
        }
        areas[lote.id]?.let { area ->
            area.isEnabled = hayLibres
            area.contentDescription = if (hayLibres) {
                resources.getQuantityString(R.plurals.desc_lote_libres, libres, libres, nombre)
            } else {
                getString(R.string.desc_lote_sin_libres, nombre)
            }
        }
    }

    private fun mostrarEstado(mensaje: Int, cargando: Boolean) {
        binding.llEstado.visibility = View.VISIBLE
        binding.pbCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        binding.btnReintentar.visibility = View.GONE
        binding.tvEstado.setText(mensaje)
    }

    /** Sin red o con permiso denegado se avisa y se ofrece reintentar; la app no se cierra. */
    private fun mostrarError(error: Exception) {
        mostrarEstado(mensajeDeError(error, R.string.msg_error_cajones), cargando = false)
        binding.btnReintentar.visibility = View.VISIBLE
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

        /**
         * Veces el ancho de la pantalla. Hasta 2: el VectorDrawable se pinta en un bitmap del
         * tamaño de la vista, y más grande ocuparía demasiada memoria.
         */
        private val NIVELES_ZOOM = floatArrayOf(1f, 1.5f, 2f)

        private const val TAMANO_ROTULO_SP = 10f
        private const val PASO_ROTULO_SP = 2f
        private const val SOMBRA_ETIQUETA = 3f
        private const val ROTACION_ETIQUETA = -90f
    }
}
