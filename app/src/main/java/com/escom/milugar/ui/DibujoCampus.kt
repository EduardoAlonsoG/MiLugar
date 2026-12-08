package com.escom.milugar.ui

import android.content.Context
import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import com.escom.milugar.R
import com.escom.milugar.databinding.VistaMapaCampusBinding
import com.escom.milugar.model.Ancla
import com.escom.milugar.model.EstiloEtiqueta
import com.escom.milugar.model.EtiquetaCampus
import com.escom.milugar.model.GeometriaCampus
import com.escom.milugar.model.LoteLayout

/**
 * Lote C.17 · El mapa del campus que comparten MapaActivity (vista previa, en la barra inferior) y
 * MapaCampusActivity (para elegir estacionamiento). Maneja el <include> de vista_mapa_campus.xml.
 *
 * - El dibujo es un VectorDrawable. Encima, en flMapa, se colocan los textos y un área por
 *   estacionamiento, con las coordenadas del viewBox de GeometriaCampus pasadas a píxeles con la
 *   misma escala que el dibujo, así que coinciden con cualquier zoom.
 * - Cada estacionamiento muestra cuántos cajones tiene libres. Sin libres se ve gris y punteado.
 * - Con [alTocar] en null el mapa es sólo informativo: las áreas no responden al toque.
 *
 * No es una vista propia: es una clase que arma vistas comunes dentro del layout (DC.12).
 */
class DibujoCampus(
    private val vista: VistaMapaCampusBinding,
    private val alTocar: ((LoteLayout) -> Unit)?
) {

    private val contexto: Context = vista.root.context

    /** Posición en NIVELES_ZOOM. 0 = el campus completo a lo ancho del espacio disponible. */
    private var zoom = 0

    /** Ancho en píxeles del mapa con zoom 0. Se conoce hasta que la pantalla se acomoda. */
    private var anchoBase = 0

    private val areas = mutableMapOf<String, View>()
    private val rotulos = mutableMapOf<String, TextView>()
    private val etiquetas = mutableListOf<Pair<EtiquetaCampus, TextView>>()

    /** Lo que hace «Reintentar» después de un error; lo fija la pantalla. */
    var alReintentar: (() -> Unit)? = null

    init {
        crearEtiquetas()
        crearEstacionamientos()
        vista.btnAcercar.setOnClickListener { cambiarZoom(1) }
        vista.btnAlejar.setOnClickListener { cambiarZoom(-1) }
        vista.btnReintentar.setOnClickListener { alReintentar?.invoke() }

        // El ancho disponible se conoce hasta que la pantalla se acomoda por primera vez
        vista.svMapa.post {
            anchoBase = vista.svMapa.width
            acomodar()
        }
    }

    // ---------------------------------------------------------------- Vistas sobre el dibujo

    /** Los textos del SVG, que el VectorDrawable no puede dibujar. */
    private fun crearEtiquetas() {
        for (etiqueta in GeometriaCampus.ETIQUETAS) {
            val texto = TextView(contexto)
            texto.setText(etiqueta.texto)
            texto.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            when (etiqueta.estilo) {
                EstiloEtiqueta.EDIFICIO -> {
                    // Blanco con sombra oscura, como el contorno que trae el SVG
                    texto.setTextColor(color(R.color.white))
                    texto.setShadowLayer(SOMBRA_ETIQUETA, 0f, 0f, color(R.color.black))
                    texto.setTypeface(texto.typeface, Typeface.BOLD)
                }
                EstiloEtiqueta.ZONA -> {
                    texto.setTextColor(color(R.color.text_muted))
                    texto.setTypeface(texto.typeface, Typeface.BOLD)
                }
                EstiloEtiqueta.DESCRIPCION -> texto.setTextColor(color(R.color.text_muted))
            }
            if (etiqueta.girada) texto.rotation = ROTACION_ETIQUETA
            vista.flMapa.addView(texto)
            etiquetas.add(etiqueta to texto)
        }
    }

    /**
     * Por estacionamiento, un área del tamaño de su rect.lote-hit y un rótulo con el nombre y los
     * libres, centrado sobre ella. Empiezan con 0 libres hasta que llega la disponibilidad.
     */
    private fun crearEstacionamientos() {
        for (lote in GeometriaCampus.LOTES) {
            val area = View(contexto)
            area.setBackgroundResource(R.drawable.bg_lote_mapa)
            area.isFocusable = true // TalkBack lee el nombre y el conteo aunque sea informativo

            val rotulo = TextView(contexto)
            rotulo.setBackgroundResource(R.drawable.bg_chip_lote)
            rotulo.setTextColor(color(R.color.white))
            rotulo.setTypeface(rotulo.typeface, Typeface.BOLD)
            rotulo.gravity = Gravity.CENTER
            val relleno = contexto.resources.getDimensionPixelSize(R.dimen.padding_chip)
            rotulo.setPadding(relleno * 2, relleno, relleno * 2, relleno)
            // El área ya lo anuncia con su contentDescription; el rótulo no se repite
            rotulo.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO

            val tocar = alTocar
            if (tocar != null) {
                area.setOnClickListener { tocar(lote) }
                rotulo.setOnClickListener { tocar(lote) }
            }

            vista.flMapa.addView(area)
            vista.flMapa.addView(rotulo)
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
        vista.btnAlejar.isEnabled = puedeAlejar
        vista.btnAlejar.alpha = if (puedeAlejar) 1f else OPACIDAD_DESHABILITADO
        vista.btnAcercar.isEnabled = puedeAcercar
        vista.btnAcercar.alpha = if (puedeAcercar) 1f else OPACIDAD_DESHABILITADO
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
        vista.ivCampus.layoutParams = FrameLayout.LayoutParams(ancho, alto)
        vista.flMapa.visibility = View.VISIBLE

        for ((etiqueta, texto) in etiquetas) {
            texto.setTextSize(TypedValue.COMPLEX_UNIT_PX, etiqueta.estilo.tamano * escala)
            colocarEtiqueta(etiqueta, texto, escala)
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
    private fun colocarEtiqueta(etiqueta: EtiquetaCampus, texto: TextView, escala: Float) {
        texto.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        val ancho = texto.measuredWidth
        val alto = texto.measuredHeight
        val x = etiqueta.x * escala
        val y = etiqueta.y * escala
        // Del borde de arriba de la vista a la línea base del texto
        val aBase = -texto.paint.fontMetrics.top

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
        texto.layoutParams = parametros
    }

    private fun centrarEn(vistaCentrada: View, x: Float, y: Float) {
        vistaCentrada.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        val parametros = FrameLayout.LayoutParams(vistaCentrada.measuredWidth, vistaCentrada.measuredHeight)
        parametros.leftMargin = (x - vistaCentrada.measuredWidth / 2f).toInt()
        parametros.topMargin = (y - vistaCentrada.measuredHeight / 2f).toInt()
        vistaCentrada.layoutParams = parametros
    }

    // ---------------------------------------------------------------- Estado

    /** Pone el conteo de cada estacionamiento; los que no vienen en el mapa quedan con 0. */
    fun mostrarLibres(libres: Map<String, Int>) {
        for (lote in GeometriaCampus.LOTES) mostrarLibres(lote, libres[lote.id] ?: 0)
    }

    /**
     * Texto, conteo y estado de un estacionamiento. Sin libres queda gris; si el mapa es para
     * elegir, además deja de responder al toque.
     */
    private fun mostrarLibres(lote: LoteLayout, libres: Int) {
        val nombre = contexto.getString(lote.nombre)
        val conteo = contexto.resources.getQuantityString(R.plurals.libres_lote, libres, libres)
        val hayLibres = libres > 0

        rotulos[lote.id]?.let { rotulo ->
            rotulo.text = contexto.getString(
                R.string.formato_lugar_ubicacion, contexto.getString(lote.nombreCorto), conteo
            )
            rotulo.isEnabled = hayLibres
        }
        areas[lote.id]?.let { area ->
            area.isEnabled = hayLibres
            area.contentDescription = if (hayLibres) {
                contexto.resources.getQuantityString(R.plurals.desc_lote_libres, libres, libres, nombre)
            } else {
                contexto.getString(R.string.desc_lote_sin_libres, nombre)
            }
        }
    }

    fun mostrarCargando() = mostrarEstado(R.string.msg_cargando_disponibilidad, cargando = true)

    fun mostrarMensaje(@StringRes mensaje: Int) = mostrarEstado(mensaje, cargando = false)

    /** Sin red o con permiso denegado se avisa y se ofrece reintentar; la app no se cierra. */
    fun mostrarError(@StringRes mensaje: Int) {
        mostrarEstado(mensaje, cargando = false)
        vista.btnReintentar.visibility = View.VISIBLE
    }

    fun ocultarEstado() {
        vista.llEstado.visibility = View.GONE
    }

    private fun mostrarEstado(@StringRes mensaje: Int, cargando: Boolean) {
        vista.llEstado.visibility = View.VISIBLE
        vista.pbCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        vista.btnReintentar.visibility = View.GONE
        vista.tvEstado.setText(mensaje)
    }

    private fun color(id: Int): Int = ContextCompat.getColor(contexto, id)

    companion object {
        /**
         * Veces el ancho disponible. Hasta 2 (DC.11): el VectorDrawable se pinta en un bitmap del
         * tamaño de la vista, y más grande ocuparía demasiada memoria.
         */
        private val NIVELES_ZOOM = floatArrayOf(1f, 1.5f, 2f)

        private const val TAMANO_ROTULO_SP = 10f
        private const val PASO_ROTULO_SP = 2f
        private const val SOMBRA_ETIQUETA = 3f
        private const val ROTACION_ETIQUETA = -90f

        /** El fondo de los botones no tiene estado deshabilitado: se atenúa con la opacidad. */
        const val OPACIDAD_DESHABILITADO = 0.5f
    }
}
