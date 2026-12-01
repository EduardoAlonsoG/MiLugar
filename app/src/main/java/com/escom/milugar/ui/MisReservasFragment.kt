package com.escom.milugar.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.escom.milugar.R
import com.escom.milugar.data.AuthRepository
import com.escom.milugar.data.ReservaAdapter
import com.escom.milugar.data.ReservaRepository
import com.escom.milugar.databinding.FragmentMisReservasBinding
import com.escom.milugar.model.Reserva
import com.escom.milugar.util.mensajeDeError
import com.google.android.material.snackbar.Snackbar

/**
 * Pestaña Mis reservas.
 *
 * Lote 5.5: muestra el ProgressBar de la Fase 3 mientras llega la respuesta de Firestore, llena el
 * RecyclerView de la Fase 4 y oculta el progreso en los dos caminos, el de éxito y el de error.
 */
class MisReservasFragment : Fragment() {

    private var _binding: FragmentMisReservasBinding? = null
    private val binding get() = _binding!!

    private val reservas = mutableListOf<Reserva>()
    private lateinit var adaptador: ReservaAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMisReservasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adaptador = ReservaAdapter(reservas)
        binding.rvReservas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvReservas.adapter = adaptador
    }

    /** Se recarga cada vez que la pestaña vuelve a verse, por ejemplo después de apartar. */
    override fun onResume() {
        super.onResume()
        cargarReservas()
    }

    @SuppressLint("NotifyDataSetChanged") // D4.10: se acepta como lo plantea la lección
    private fun cargarReservas() {
        // Lote 5.6: sólo con sesión y con el UID de la cuenta actual
        val uid = AuthRepository.uidActual()
        if (uid == null) {
            binding.tvSinReservas.visibility = View.VISIBLE
            return
        }

        binding.pbCargando.visibility = View.VISIBLE
        binding.tvSinReservas.visibility = View.GONE

        // D5.7: la lista llega después, a una de estas dos funciones; no se devuelve con return
        ReservaRepository.misReservas(
            uid,
            alRecibir = { lista ->
                if (_binding == null) return@misReservas // La pestaña ya no se ve
                binding.pbCargando.visibility = View.GONE
                reservas.clear()
                reservas.addAll(lista)
                adaptador.notifyDataSetChanged()
                binding.tvSinReservas.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
            },
            alFallar = { error ->
                if (_binding == null) return@misReservas
                binding.pbCargando.visibility = View.GONE
                binding.tvSinReservas.visibility = View.VISIBLE
                // Sin red o con permiso denegado se avisa; la app no se cierra
                Snackbar.make(
                    binding.root, mensajeDeError(error, R.string.msg_error_reservas), Snackbar.LENGTH_LONG
                ).show()
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
