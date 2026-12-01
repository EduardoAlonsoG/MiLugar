package com.escom.milugar.util

import java.text.Normalizer
import java.util.Locale

/**
 * D4.4 · Pasa a minúsculas y quita los acentos, para que «cajon» encuentre «Cajón» y «area»
 * encuentre «Área». Se aplica a los dos lados de la comparación.
 */
fun normalizar(texto: String): String =
    Normalizer.normalize(texto.lowercase(Locale.getDefault()), Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
