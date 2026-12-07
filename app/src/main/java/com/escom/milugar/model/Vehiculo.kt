package com.escom.milugar.model

/**
 * Un vehículo de la cuenta, en la Realtime Database: usuarios/{uid}/vehiculos/{placa} (DC.5).
 *
 * D5.5: `var` y valores predeterminados, para que getValue() pueda reconstruirlo al leer.
 *
 * @property placa en mayúsculas; también es la clave del nodo, así que no se repite en una cuenta
 * @property principal el que el Spinner de la selección de lugar ofrece primero (Lote C.6)
 */
data class Vehiculo(
    var placa: String = "",
    var modelo: String = "",
    var color: String = "",
    var principal: Boolean = false
)
