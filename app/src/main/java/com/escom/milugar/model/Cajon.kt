package com.escom.milugar.model

/**
 * Un cajón de estacionamiento.
 *
 * @property clave formato A-01: letra de serie, guion y dos dígitos (decisión del Lote 0)
 * @property nivel 1 para la serie A, 2 para la serie B
 * @property zona área a la que pertenece, por ejemplo «Área de docentes»
 * @property disponible false si ya está apartado
 */
data class Cajon(
    val clave: String,
    val nivel: Int,
    val zona: String,
    val disponible: Boolean
)
