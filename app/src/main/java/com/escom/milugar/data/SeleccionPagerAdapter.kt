package com.escom.milugar.data

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.escom.milugar.model.GeometriaCampus
import com.escom.milugar.ui.LoteFragment
import com.escom.milugar.ui.MisReservasFragment

/**
 * Lote 4.5 · Adaptador del ViewPager2 de la selección de lugar.
 *
 * Después del C.17: una pestaña por estacionamiento, en el orden de GeometriaCampus.LOTES
 * (Oriente, Sur, Poniente 1 y Poniente 2), y al final Mis reservas. Las de estacionamiento usan el
 * mismo fragment con distinto argumento. Antes se llamaba NivelPagerAdapter.
 */
class SeleccionPagerAdapter(actividad: FragmentActivity) : FragmentStateAdapter(actividad) {

    override fun getItemCount(): Int = PESTANA_MIS_RESERVAS + 1

    override fun createFragment(position: Int): Fragment =
        if (position < GeometriaCampus.LOTES.size) {
            LoteFragment.nuevo(GeometriaCampus.LOTES[position].id)
        } else {
            MisReservasFragment()
        }

    companion object {
        /** La primera pestaña de estacionamiento, con la que abre la selección. */
        const val PESTANA_PRIMER_LOTE = 0

        /** Después de los cuatro estacionamientos. */
        val PESTANA_MIS_RESERVAS = GeometriaCampus.LOTES.size
    }
}
