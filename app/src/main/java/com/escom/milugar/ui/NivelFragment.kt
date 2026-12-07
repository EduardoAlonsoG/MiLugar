package com.escom.milugar.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.escom.milugar.R
import com.escom.milugar.SeleccionLugarActivity
import com.escom.milugar.data.CajonAdapter
import com.escom.milugar.data.CajonRepository
import com.escom.milugar.data.OcupacionRepository
import com.escom.milugar.databinding.FragmentNivelBinding
import com.escom.milugar.model.Cajon
import com.escom.milugar.model.Ocupacion
import com.escom.milugar.util.mensajeDeError
import com.escom.milugar.util.normalizar
import com.google.android.material.snackbar.Snackbar

/**
 * Lote 4.5 · Lista de cajones de un nivel (pestañas Nivel 1 y Nivel 2).
 *
 * D4.7: el nivel llega por Bundle, nunca por el constructor, porque el sistema vuelve a crear el
 * fragment por su cuenta. Se crea siempre con [nuevo].
 *
 * Lote C.8: un cajón está libre u ocupado según la fecha y el horario elegidos en
 * SeleccionLugarActivity (DC.6). Sin fecha ni hora no se muestra ninguno.
 */
class NivelFragment : Fragment() {

    private var _binding: FragmentNivelBinding? = null
    private val binding get() = _binding!!

    // Lote 4.4: la lista completa del nivel y la visible, que es la que ve el adaptador
    private val completa = mutableListOf<Cajon>()
    private val visible = mutableListOf<Cajon>()
    private lateinit var adaptador: CajonAdapter

    /**
     * Lote C.8: número de la consulta más reciente. Si el horario cambia dos veces seguidas, la
     * respuesta de la consulta anterior puede llegar después; con este número se descarta.
     */
    private var consulta = 0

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
        // El fragment vive dentro de SeleccionLugarActivity: tocar una tarjeta la marca como
        // elegida en esa pantalla, no abre otra (Lote 4.3)
        adaptador = CajonAdapter(visible) { cajon -> actividad()?.elegirCajon(cajon) }
        binding.rvCajones.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCajones.adapter = adaptador

        cargarCajones()
    }

    /**
     * Lote C.7 · Lee los cajones del nivel desde Firestore y, Lote C.8, las ocupaciones del día
     * elegido, para marcar cuáles están ocupados en el horario elegido. D5.7: las respuestas
     * llegan después; mientras tanto se ve el progreso, que se oculta en todos los caminos.
     */
    fun cargarCajones() {
        if (_binding == null) return
        val numero = ++consulta

        // Lote C.8: la fecha y la hora se eligen antes que el cajón
        val pantalla = actividad()
        val fecha = pantalla?.fecha
        val hora = pantalla?.hora
        if (pantalla == null || fecha == null || hora == null) {
            mostrarMensaje(R.string.msg_elige_fecha_primero)
            return
        }
        val inicio = Ocupacion.minutosDe(hora)
        val fin = Ocupacion.finDe(inicio, pantalla.horas)

        binding.pbCargando.visibility = View.VISIBLE
        binding.tvSinCajones.visibility = View.GONE

        val nivel = requireArguments().getInt(ARG_NIVEL)
        CajonRepository.delNivel(
            nivel,
            alRecibir = { cajones ->
                if (esVigente(numero)) {
                    marcarOcupados(numero, cajones, fecha, inicio, fin)
                }
            },
            alFallar = { error -> if (esVigente(numero)) mostrarError(error) }
        )
    }

    /** Lote C.8 · Segunda lectura: qué cajones tienen un bloque que se cruza con el horario. */
    private fun marcarOcupados(numero: Int, cajones: List<Cajon>, fecha: String, inicio: Int, fin: Int) {
        OcupacionRepository.delDia(
            fecha,
            alRecibir = { ocupaciones ->
                if (!esVigente(numero)) return@delDia
                // Una ocupación por cajón en ese día (DC.6), así que se buscan por clave
                val porCajon = ocupaciones.associateBy { it.cajon }
                for (cajon in cajones) {
                    cajon.disponible = porCajon[cajon.clave]?.estaLibre(inicio, fin) ?: true
                }
                mostrarCajones(cajones)
            },
            alFallar = { error -> if (esVigente(numero)) mostrarError(error) }
        )
    }

    /** true si la vista sigue existiendo y nadie pidió otra consulta mientras ésta respondía. */
    private fun esVigente(numero: Int): Boolean = _binding != null && numero == consulta

    private fun mostrarCajones(cajones: List<Cajon>) {
        binding.pbCargando.visibility = View.GONE
        binding.tvResultados.visibility = View.VISIBLE
        completa.clear()
        completa.addAll(cajones)
        if (cajones.isEmpty()) {
            binding.tvSinCajones.setText(R.string.msg_sin_cajones)
            binding.tvSinCajones.visibility = View.VISIBLE
        }
        // Si ya había texto en el SearchView, se aplica sobre la lista recién llegada
        filtrar(actividad()?.textoBusqueda.orEmpty())
    }

    /** Vacía la lista y deja sólo un mensaje en su lugar. */
    @SuppressLint("NotifyDataSetChanged") // D4.10: se acepta como lo plantea la lección
    private fun mostrarMensaje(@StringRes mensaje: Int) {
        completa.clear()
        visible.clear()
        adaptador.notifyDataSetChanged()
        binding.pbCargando.visibility = View.GONE
        binding.tvResultados.visibility = View.GONE
        binding.tvSinCajones.setText(mensaje)
        binding.tvSinCajones.visibility = View.VISIBLE
    }

    /** Sin red o con permiso denegado se avisa; la app no se cierra (Lote 5.6). */
    private fun mostrarError(error: Exception) {
        mostrarMensaje(R.string.msg_error_cajones)
        Snackbar.make(
            binding.root, mensajeDeError(error, R.string.msg_error_cajones), Snackbar.LENGTH_LONG
        ).show()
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
