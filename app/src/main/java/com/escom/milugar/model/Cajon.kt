package com.escom.milugar.model

import com.google.firebase.firestore.Exclude

/**
 * Un cajón de estacionamiento. Desde el Lote C.7 vive en Firestore, en cajones/{clave}.
 *
 * D5.5: `var` y valores predeterminados, para que toObject() pueda reconstruirlo al leer.
 *
 * @property clave formato A-01: letra de serie, guion y dos dígitos (decisión del Lote 0)
 * @property nivel 1 para la serie A, 2 para la serie B
 * @property zona área a la que pertenece, por ejemplo «Área de docentes»
 * @property lote estacionamiento del campus donde está, por ejemplo «lote-oriente». Es el id
 *           de LoteLayout en GeometriaCampus (Lote C.17); vacío si todavía no se asigna.
 * @property disponible si está libre en el horario que se consulta. @Exclude: no se guarda en
 *           Firestore, porque depende del horario; desde el Lote C.8 se calcula con las
 *           ocupaciones (DC.6).
 */
data class Cajon(
    var clave: String = "",
    var nivel: Int = 0,
    var zona: String = "",
    var lote: String = "",
    @get:Exclude var disponible: Boolean = true
)
