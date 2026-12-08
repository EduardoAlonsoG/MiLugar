package com.escom.milugar.util

/**
 * Claves de los extras que viajan en los Intent entre pantallas (D2.3).
 *
 * Ninguna clave se escribe como literal en una Activity: si la que envía y la que recibe
 * no usan exactamente la misma cadena, el dato llega nulo sin marcar ningún error.
 */
object Extras {
    const val LUGAR = "extra_lugar"
    const val NIVEL = "extra_nivel"
    const val ZONA = "extra_zona"
    const val PLACA = "extra_placa"
    const val FECHA = "extra_fecha"
    const val HORA = "extra_hora"
    const val HORAS = "extra_horas"
    const val FOLIO = "extra_folio"
    const val UID = "extra_uid"

    /** Fase 4: pestaña con la que abre SeleccionLugarActivity (por ejemplo, Mis reservas). */
    const val PESTANA = "extra_pestana"

    /** Lote C.17: id del estacionamiento del mapa, por ejemplo «lote-oriente» (GeometriaCampus). */
    const val LOTE = "extra_lote"
}
