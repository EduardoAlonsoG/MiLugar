package com.escom.milugar.model

/**
 * Un mensaje del formulario de Contáctanos, en Firestore: mensajes/{id} (Lote C.12).
 *
 * La app sólo los crea; el equipo los lee en la consola. No se envía ningún correo (sección 1.2
 * de FASES2.md). D5.5: `var` y valores predeterminados.
 *
 * @property enviado milisegundos desde 1970
 */
data class Mensaje(
    var uid: String = "",
    var nombre: String = "",
    var correo: String = "",
    var asunto: String = "",
    var texto: String = "",
    var enviado: Long = 0L
)
