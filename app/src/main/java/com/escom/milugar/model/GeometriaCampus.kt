package com.escom.milugar.model

import androidx.annotation.StringRes
import com.escom.milugar.R

/**
 * Lote C.17 · Toda la geometría del mapa interactivo, en un solo archivo para ajustarla cuando se
 * midan los lugares reales.
 *
 * - Nivel 1 (MapaCampusActivity): dónde está cada estacionamiento sobre el dibujo del campus y
 *   dónde van los textos, en unidades del viewBox de campus-escom-3d.svg (1242 × 1955).
 * - Nivel 2 (DetalleLoteActivity): cómo se acomodan los cajones de cada estacionamiento, en filas.
 *
 * Ninguna cantidad de cajones sale de aquí: la capacidad de una fila sólo dice qué tanto le toca
 * del total que llegue de Firestore (ver [LoteLayout.repartir]).
 */
object GeometriaCampus {

    /** viewBox de campus-escom-3d.svg y de res/drawable/mapa_campus.xml. */
    const val ANCHO_VIEWBOX = 1242f
    const val ALTO_VIEWBOX = 1955f

    // Ids de los grupos del SVG. Son también el valor del campo `lote` de cada cajón en Firestore
    const val LOTE_ORIENTE = "lote-oriente"
    const val LOTE_SUR = "lote-sur"
    const val LOTE_PONIENTE_1 = "lote-poniente-1"
    const val LOTE_PONIENTE_2 = "lote-poniente-2"

    /**
     * Los cuatro estacionamientos. El área es la del `rect.lote-hit` del SVG: un poco más grande que
     * el dibujo, para que sea fácil tocarla.
     */
    val LOTES = listOf(
        LoteLayout(
            id = LOTE_ORIENTE,
            nombre = R.string.lote_oriente,
            nombreCorto = R.string.lote_oriente_corto,
            area = AreaMapa(598.8f, 160.9f, 175.2f, 432.8f),
            filas = listOf(
                FilaCajones(7), FilaCajones(7, pasilloDespues = true),
                FilaCajones(6), FilaCajones(6, pasilloDespues = true),
                FilaCajones(6), FilaCajones(6, pasilloDespues = true),
                FilaCajones(6), FilaCajones(6)
            )
        ),
        LoteLayout(
            id = LOTE_SUR,
            nombre = R.string.lote_sur,
            nombreCorto = R.string.lote_sur_corto,
            area = AreaMapa(684.4f, 840.8f, 126.4f, 586.4f),
            // Una franja larga y angosta: dos columnas, una a cada lado del pasillo
            filas = listOf(
                FilaCajones(17, Orientacion.VERTICAL, pasilloDespues = true),
                FilaCajones(17, Orientacion.VERTICAL)
            )
        ),
        LoteLayout(
            id = LOTE_PONIENTE_1,
            nombre = R.string.lote_poniente_1,
            nombreCorto = R.string.lote_poniente_1_corto,
            area = AreaMapa(144.4f, 919.9f, 131.0f, 137.4f),
            filas = listOf(FilaCajones(4, pasilloDespues = true), FilaCajones(4))
        ),
        LoteLayout(
            id = LOTE_PONIENTE_2,
            nombre = R.string.lote_poniente_2,
            nombreCorto = R.string.lote_poniente_2_corto,
            area = AreaMapa(139.8f, 1255.7f, 131.0f, 143.9f),
            filas = listOf(FilaCajones(4, pasilloDespues = true), FilaCajones(4))
        )
    )

    /** El estacionamiento con ese id, o null si no existe. */
    fun lote(id: String): LoteLayout? = LOTES.firstOrNull { it.id == id }

    /**
     * Los textos del SVG. Un VectorDrawable no dibuja texto, así que van como TextView encima.
     * Se omiten los rótulos de los estacionamientos: ahí van sus botones con el conteo.
     */
    val ETIQUETAS = listOf(
        EtiquetaCampus(389.9f, 190.4f, R.string.campus_edificio_gobierno),
        EtiquetaCampus(303.1f, 279.6f, R.string.campus_celex),
        EtiquetaCampus(411.6f, 459.0f, R.string.campus_biorrobotica),
        EtiquetaCampus(421.9f, 581.4f, R.string.campus_urban_data_lab),
        EtiquetaCampus(411.6f, 681.7f, R.string.campus_edificio_ia),
        EtiquetaCampus(524.0f, 503.8f, R.string.campus_edificio_principal, girada = true),
        EtiquetaCampus(288.2f, 568.7f, R.string.campus_ala_poniente, girada = true),
        EtiquetaCampus(506.3f, 987.7f, R.string.campus_fabrica_software, ancla = Ancla.INICIO),
        EtiquetaCampus(386.8f, 1210.2f, R.string.campus_cic_edificio),
        EtiquetaCampus(1072.9f, 1499.1f, R.string.campus_planta_composta),
        EtiquetaCampus(370.2f, 1677.6f, R.string.campus_condesi_ipn),
        EtiquetaCampus(1208f, 278.4f, R.string.campus_escom, EstiloEtiqueta.ZONA, ancla = Ancla.FIN),
        EtiquetaCampus(1208f, 299.4f, R.string.campus_escom_nombre, EstiloEtiqueta.DESCRIPCION, ancla = Ancla.FIN),
        EtiquetaCampus(1208f, 1069.6f, R.string.campus_cic, EstiloEtiqueta.ZONA, ancla = Ancla.FIN),
        EtiquetaCampus(1208f, 1090.6f, R.string.campus_cic_nombre, EstiloEtiqueta.DESCRIPCION, ancla = Ancla.FIN),
        EtiquetaCampus(1208f, 1336.4f, R.string.campus_cidetec, EstiloEtiqueta.ZONA, ancla = Ancla.FIN),
        EtiquetaCampus(1208f, 1357.4f, R.string.campus_cidetec_nombre, EstiloEtiqueta.DESCRIPCION, ancla = Ancla.FIN),
        EtiquetaCampus(1208f, 1672.2f, R.string.campus_condesi, EstiloEtiqueta.ZONA, ancla = Ancla.FIN),
        EtiquetaCampus(1208f, 1693.2f, R.string.campus_condesi_nombre, EstiloEtiqueta.DESCRIPCION, ancla = Ancla.FIN)
    )
}

/** Un rectángulo en unidades del viewBox: esquina superior izquierda, ancho y alto. */
data class AreaMapa(val x: Float, val y: Float, val ancho: Float, val alto: Float)

/** Hacia dónde se forman los cajones de una fila: uno junto a otro o uno debajo de otro. */
enum class Orientacion { HORIZONTAL, VERTICAL }

/**
 * Una fila de cajones dentro de un estacionamiento.
 *
 * @property capacidad cuántos lugares tiene la fila en el dibujo. Si Firestore trae otro total, se
 *           reparte en proporción a esta capacidad
 * @property orientacion las filas VERTICAL seguidas se ponen lado a lado, como columnas
 * @property pasilloDespues deja un pasillo después de esta fila
 */
data class FilaCajones(
    val capacidad: Int,
    val orientacion: Orientacion = Orientacion.HORIZONTAL,
    val pasilloDespues: Boolean = false
)

/** Un estacionamiento: su lugar en el mapa del campus y cómo se acomodan sus cajones. */
data class LoteLayout(
    val id: String,
    @StringRes val nombre: Int,
    @StringRes val nombreCorto: Int,
    val area: AreaMapa,
    val filas: List<FilaCajones>
) {
    /**
     * Reparte los cajones entre las filas de forma equitativa y determinista: los ordena por clave
     * y los asigna por posición, así un cajón cae siempre en el mismo lugar del dibujo. A cada fila
     * le toca una parte proporcional a su capacidad; lo que sobra del redondeo va a las filas con
     * la fracción más grande y, si empatan, a la primera.
     */
    fun repartir(cajones: List<Cajon>): List<List<Cajon>> {
        val ordenados = cajones.sortedBy { it.clave }
        val capacidadTotal = filas.sumOf { it.capacidad }
        if (filas.isEmpty() || capacidadTotal == 0) return emptyList()

        val total = ordenados.size
        val cuotas = filas.map { total.toDouble() * it.capacidad / capacidadTotal }
        val cantidades = cuotas.map { it.toInt() }.toMutableList()
        var sobrantes = total - cantidades.sum()
        val porFraccion = cuotas.indices.sortedWith(
            compareByDescending<Int> { cuotas[it] - cantidades[it] }.thenBy { it }
        )
        for (indice in porFraccion) {
            if (sobrantes == 0) break
            cantidades[indice]++
            sobrantes--
        }

        val reparto = mutableListOf<List<Cajon>>()
        var desde = 0
        for (cantidad in cantidades) {
            reparto.add(ordenados.subList(desde, desde + cantidad))
            desde += cantidad
        }
        return reparto
    }
}

/** Cómo se ve un texto del SVG: las clases .bl, .zn y .zs de su hoja de estilo. */
enum class EstiloEtiqueta(val tamano: Float) {
    EDIFICIO(13f),
    ZONA(21f),
    DESCRIPCION(12f)
}

/** text-anchor del SVG: el punto x es el inicio, el centro o el final del texto. */
enum class Ancla { INICIO, CENTRO, FIN }

/**
 * Un texto del mapa. (x, y) es la línea base del texto, como en el SVG.
 *
 * @property girada rotate(-90) en el SVG: se lee de abajo hacia arriba
 */
data class EtiquetaCampus(
    val x: Float,
    val y: Float,
    @StringRes val texto: Int,
    val estilo: EstiloEtiqueta = EstiloEtiqueta.EDIFICIO,
    val ancla: Ancla = Ancla.CENTRO,
    val girada: Boolean = false
)
