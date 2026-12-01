package com.escom.milugar.data

import android.content.Context
import com.escom.milugar.R
import com.escom.milugar.model.Cajon

/**
 * Cien cajones de prueba para la Fase 4, mientras no hay base de datos (deuda #3 de FASES.md).
 *
 * - Nivel 1: serie A, de A-01 a A-50. Nivel 2: serie B, de B-01 a B-50.
 * - Zonas por tramos: del 01 al 20 alumnos, del 21 al 40 docentes y del 41 al 50 visitas.
 *   Los nombres llevan acento a propósito, para probar la búsqueda sin acentos (D4.4).
 * - Uno de cada cuatro está ocupado: 03, 07, 11... Así A-03 queda ocupado, igual que en el
 *   RadioGroup de las fases anteriores.
 *
 * Recibe un Context porque los nombres de las zonas y el formato de la clave viven en
 * strings.xml (D0.3).
 */
object CajonesDemo {

    private const val CAJONES_POR_NIVEL = 50
    private const val FIN_ZONA_ALUMNOS = 20
    private const val FIN_ZONA_DOCENTES = 40

    fun generar(context: Context): List<Cajon> {
        val zonas = context.resources.getStringArray(R.array.zonas_demo)
        val cajones = mutableListOf<Cajon>()

        for (nivel in 1..2) {
            val serie = context.getString(if (nivel == 1) R.string.serie_nivel_1 else R.string.serie_nivel_2)

            for (numero in 1..CAJONES_POR_NIVEL) {
                val zona = when {
                    numero <= FIN_ZONA_ALUMNOS -> zonas[0]
                    numero <= FIN_ZONA_DOCENTES -> zonas[1]
                    else -> zonas[2]
                }
                cajones.add(
                    Cajon(
                        clave = context.getString(R.string.formato_clave_cajon, serie, numero),
                        nivel = nivel,
                        zona = zona,
                        disponible = numero % 4 != 3
                    )
                )
            }
        }
        return cajones
    }
}
