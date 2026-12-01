package com.escom.milugar.data

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.escom.milugar.ui.MisReservasFragment
import com.escom.milugar.ui.NivelFragment

/**
 * Lote 4.5 · Adaptador del ViewPager2 de la selección de lugar: Nivel 1, Nivel 2 y Mis reservas.
 * Las dos pestañas de niveles usan el mismo fragment con distinto argumento.
 */
class NivelPagerAdapter(actividad: FragmentActivity) : FragmentStateAdapter(actividad) {

    override fun getItemCount(): Int = TOTAL_PESTANAS

    override fun createFragment(position: Int): Fragment = when (position) {
        PESTANA_NIVEL_1 -> NivelFragment.nuevo(1)
        PESTANA_NIVEL_2 -> NivelFragment.nuevo(2)
        else -> MisReservasFragment()
    }

    companion object {
        const val PESTANA_NIVEL_1 = 0
        const val PESTANA_NIVEL_2 = 1
        const val PESTANA_MIS_RESERVAS = 2
        private const val TOTAL_PESTANAS = 3
    }
}
