package com.escom.milugar.model

/**
 * Perfil del usuario en Realtime Database, en el nodo usuarios/{uid} (D5.6).
 *
 * D5.5: todas las propiedades llevan valor predeterminado, para que Firebase tenga un constructor
 * sin argumentos al leer. Van con `var` y no con `val`: el lector de Firebase asigna cada campo
 * con su setter, y una `val` no lo tiene, así que el dato leído se quedaría en el valor vacío.
 */
data class Usuario(
    var nombre: String = "",
    var boleta: String = "",
    var correo: String = "",
    var carrera: String = ""
)
