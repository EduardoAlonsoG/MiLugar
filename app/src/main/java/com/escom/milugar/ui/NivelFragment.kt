package com.escom.milugar.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.escom.milugar.R
import com.escom.milugar.SeleccionLugarActivity
import com.escom.milugar.data.CajonAdapter
import com.escom.milugar.data.CajonesDemo
import com.escom.milugar.databinding.FragmentNivelBinding
import com.escom.milugar.model.Cajon
import com.escom.milugar.util.normalizar

/**
 * Lote 4.5 · Lista de cajones de un nivel (pestañas Nivel 1 y Nivel 2).
 *
 * D4.7: el nivel llega por Bundle, nunca por el constructor, porque el sistema vuelve a crear el
 * fragment por su cuenta. Se crea siempre con [nuevo].
 */
class NivelFragment : Fragment() {

    private var _binding: FragmentNivelBinding? = null
    private val binding get() = _binding!!

    // Lote 4.4: la lista completa del nivel y la visible, que es la que ve el adaptador
    private val completa = mutableListOf<Cajon>()
    private val visible = mutableListOf<Cajon>()
    private lateinit var adaptador: CajonAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNivelBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val nivel = requireArguments().getInt(ARG_NIVEL)

        completa.clear()
        completa.addAll(CajonesDemo.generar(requireContext()).filter { it.nivel == nivel })

        // El fragment vive dentro de SeleccionLugarActivity: tocar una tarjeta la marca como
        // elegida en esa pantalla, no abre otra (Lote 4.3)
        adaptador = CajonAdapter(visible) { cajon -> actividad()?.elegirCajon(cajon) }
        binding.rvCajones.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCajones.adapter = adaptador

        // Si ya había texto en el SearchView cuando se creó esta pestaña, se aplica de una vez
        filtrar(actividad()?.textoBusqueda.orEmpty())
    }

    /**
     * Lote 4.4 · Vacía la lista visible, recorre la completa y agrega los cajones cuya clave o zona
     * contienen el texto, sin importar mayúsculas ni acentos (D4.4).
     */
    @SuppressLint("NotifyDataSetChanged") // D4.10: se acepta como lo plantea la lección
    fun filtrar(texto: String) {
        if (_binding == null) return // La vista todavía no existe o ya se destruyó

        val buscado = normalizar(texto.trim())
        visible.clear()
        for (cajon in completa) {
            if (normalizar(cajon.clave).contains(buscado) || normalizar(cajon.zona).contains(buscado)) {
                visible.add(cajon)
            }
        }
        adaptador.notifyDataSetChanged()
        binding.tvResultados.text =
            resources.getQuantityString(R.plurals.resultados_cajones, visible.size, visible.size)
    }

    private fun actividad(): SeleccionLugarActivity? = activity as? SeleccionLugarActivity

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // El fragment puede sobrevivir a su vista; no hay que retenerla
    }

    companion object {
        private const val ARG_NIVEL = "arg_nivel"

        /** D4.7: los datos van en arguments, no en el constructor. */
        fun nuevo(nivel: Int): NivelFragment {
            val fragment = NivelFragment()
            val argumentos = Bundle()
            argumentos.putInt(ARG_NIVEL, nivel)
            fragment.arguments = argumentos
            return fragment
        }
    }
}
