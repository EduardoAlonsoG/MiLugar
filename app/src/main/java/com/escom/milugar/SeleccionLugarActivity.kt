package com.escom.milugar

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import com.escom.milugar.data.AuthRepository
import com.escom.milugar.data.AvisoRepository
import com.escom.milugar.data.CargaLotes
import com.escom.milugar.data.NivelPagerAdapter
import com.escom.milugar.data.ReservaRepository
import com.escom.milugar.data.VehiculoRepository
import com.escom.milugar.databinding.ActivitySeleccionLugarBinding
import com.escom.milugar.model.Aviso
import com.escom.milugar.model.Cajon
import com.escom.milugar.model.Ocupacion
import com.escom.milugar.model.Reserva
import com.escom.milugar.ui.NivelFragment
import com.escom.milugar.util.Extras
import com.escom.milugar.util.Notificaciones
import com.escom.milugar.util.mensajeDeError
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayoutMediator
import java.util.Calendar

/**
 * Selección y reserva de un cajón. Es la pantalla que más cambia en el proyecto:
 *
 * - Fase 2: diálogo de apartado, paso de datos y notificación.
 * - Fase 3: ProgressBar de búsqueda e ida y vuelta a FechaHoraActivity. La fila de
 *   sincronización (ProgressBar circular) se quitó en el C.0: no estaba ligada a ninguna carga.
 * - Fase 4: menú de opciones (4.1), lista con RecyclerView en fragments (4.3), SearchView (4.4),
 *   pestañas con ViewPager2 (4.5) y Spinner de vehículo (4.6).
 * - Lotes C: cajones de Firestore (C.7), disponibilidad según la fecha y el horario (C.8) y
 *   apartado sin traslapes con una transacción (C.9). El Spinner usa los vehículos de la cuenta (C.6). La cancelación (C.10) vive en
 *   MisReservasFragment.
 */
class SeleccionLugarActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeleccionLugarBinding

    /** Reserva aceptada en el diálogo que espera la respuesta del permiso de notificaciones. */
    private var reservaPendiente: Intent? = null

    // Lote 3.3: fecha, hora de entrada y duración que regresa FechaHoraActivity.
    // Lote C.8: los fragments de nivel las leen para saber qué cajones están ocupados.
    var fecha: String? = null
        private set
    var hora: String? = null
        private set
    var horas = 0
        private set

    /** Lote 4.3: el cajón que se tocó en la lista de algún nivel. */
    private var cajonElegido: Cajon? = null

    /** Lote 4.6: placa del vehículo elegido en el Spinner. */
    private var vehiculoElegido: String? = null

    /** Lote 4.4: lo que está escrito en el SearchView. Los fragments lo leen al crearse. */
    var textoBusqueda = ""
        private set

    /** true después de abrir la confirmación: al volver de ahí se limpia la selección. */
    private var reservaEnviada = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySeleccionLugarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbSeleccion)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Flecha para regresar al mapa
        // En esta pantalla el FAB aparta el cajón elegido, igual que el botón Apartar
        configurarNavegacionInferior(binding.root, R.id.nav_mapa, esPantallaPrincipal = false) { apartarLugar() }

        configurarPestanas()
        configurarVehiculos()

        binding.btnApartarLugar.setOnClickListener { apartarLugar() }
        binding.btnBuscarCajones.setOnClickListener { buscarCajones() }
        binding.btnBuscarEnMapa.setOnClickListener { abrirMapa() }
        binding.btnElegirFechaHora.setOnClickListener { abrirFechaHora() }
    }

    // ---------------------------------------------------------------- Lote 4.5 · Pestañas

    private fun configurarPestanas() {
        binding.vpNiveles.adapter = NivelPagerAdapter(this)

        val titulos = intArrayOf(R.string.tab_nivel_1, R.string.tab_nivel_2, R.string.tab_mis_reservas)
        TabLayoutMediator(binding.tabNiveles, binding.vpNiveles) { pestana, posicion ->
            pestana.setText(titulos[posicion])
        }.attach() // D4.6: sin attach() las pestañas quedan vacías y no responden

        // Desde el drawer o el menú principal se puede llegar directo a «Mis reservas»
        val pestanaInicial = intent.getIntExtra(Extras.PESTANA, NivelPagerAdapter.PESTANA_NIVEL_1)
        binding.vpNiveles.setCurrentItem(pestanaInicial, false)
    }

    // ---------------------------------------------------------------- Lote 4.6 · Spinner

    private fun configurarVehiculos() {
        binding.spVehiculo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            // D4.8: se dispara solo al poner el adaptador, con la posición elegida, así que el
            // vehículo principal queda elegido aunque el usuario no toque el Spinner
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                vehiculoElegido = parent?.getItemAtPosition(position).toString()
            }

            // D4.8: vacío a propósito; con el TODO() que genera Android Studio, la app truena
            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        // Lote C.6: sin vehículos se ofrece registrar uno; al volver, onResume() recarga el Spinner
        binding.btnAgregarVehiculo.setOnClickListener {
            startActivity(Intent(this, AgregarVehiculoActivity::class.java))
        }
    }

    /**
     * Lote C.6 · Llena el Spinner con las placas de la cuenta (Realtime Database, DC.5), la
     * principal primero porque así las ordena VehiculoRepository. Se llama en onResume(), así que
     * también recoge el vehículo recién agregado. Conserva el vehículo que ya estaba elegido.
     */
    private fun cargarVehiculos() {
        val uid = AuthRepository.uidActual() ?: return

        VehiculoRepository.listar(
            uid,
            alRecibir = { lista ->
                val placas = lista.map { it.placa }
                if (placas.isEmpty()) {
                    // Sin vehículos no se puede apartar: apartarLugar() revisa vehiculoElegido
                    vehiculoElegido = null
                    binding.llVehiculo.visibility = View.GONE
                    binding.llSinVehiculos.visibility = View.VISIBLE
                    return@listar
                }
                binding.llSinVehiculos.visibility = View.GONE
                binding.llVehiculo.visibility = View.VISIBLE

                val anterior = placas.indexOf(vehiculoElegido)
                val adaptador = ArrayAdapter(this, android.R.layout.simple_spinner_item, placas)
                adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spVehiculo.adapter = adaptador
                binding.spVehiculo.setSelection(if (anterior >= 0) anterior else 0, false)
                // Se fija aquí también: el listener sólo avisa si la posición cambió
                vehiculoElegido = placas[binding.spVehiculo.selectedItemPosition]
            },
            alFallar = { error ->
                Snackbar.make(
                    binding.root, mensajeDeError(error, R.string.msg_error_vehiculos), Snackbar.LENGTH_LONG
                ).show()
            }
        )
    }

    override fun onResume() {
        super.onResume()
        cargarVehiculos()
    }

    // ---------------------------------------------------------------- Lote 4.3 · Cajón elegido

    /** La llama NivelFragment al tocar una tarjeta. Un cajón ocupado no se puede elegir. */
    fun elegirCajon(cajon: Cajon) {
        if (!cajon.disponible) {
            // D2.2: binding.root como vista
            Snackbar.make(binding.root, R.string.msg_lugar_apartado, Snackbar.LENGTH_SHORT).show()
            return
        }
        cajonElegido = cajon
        binding.tvCajonElegido.text = getString(R.string.formato_cajon_elegido, cajon.clave)
    }

    private fun limpiarSeleccion() {
        cajonElegido = null
        binding.tvCajonElegido.setText(R.string.sin_cajon)
    }

    // ---------------------------------------------------------------- Lote 4.1 · Menú de opciones

    /** D0.5: sólo se llama porque la pantalla registró su Toolbar con setSupportActionBar(). */
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_buscar, menu)
        menuInflater.inflate(R.menu.menu_seleccion, menu)
        configurarBusqueda(menu)
        // TEMPORAL · Lote C.17: la asignación de estacionamientos sólo aparece en la versión debug
        menu.findItem(R.id.action_asignar_lotes).isVisible =
            (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_actualizar_lista -> {
                buscarCajones()
                true
            }
            R.id.action_elegir_fecha_hora -> {
                abrirFechaHora()
                true
            }
            R.id.action_limpiar_seleccion -> {
                limpiarSeleccion()
                true
            }
            R.id.action_asignar_lotes -> {
                asignarLotes()
                true
            }
            // Incluye la flecha de regreso, que termina en onSupportNavigateUp()
            else -> super.onOptionsItemSelected(item)
        }
    }

    /**
     * TEMPORAL · Lote C.17. Pone el campo `lote` a los cajones de Firestore y dice cuántos se
     * actualizaron. Se borra, junto con data/CargaLotes.kt, en cuanto la consola lo muestre.
     */
    private fun asignarLotes() {
        Snackbar.make(binding.root, R.string.msg_asignando_lotes, Snackbar.LENGTH_SHORT).show()
        CargaLotes.asignar { actualizados, fallidos, sinPermiso ->
            val mensaje = when {
                sinPermiso -> getString(R.string.msg_lotes_sin_permiso)
                fallidos == 0 -> getString(R.string.msg_lotes_asignados, actualizados)
                else -> getString(R.string.msg_lotes_fallidos, actualizados, fallidos)
            }
            Snackbar.make(binding.root, mensaje, Snackbar.LENGTH_INDEFINITE)
                .setAction(R.string.accion_ok) { }
                .setActionTextColor(ContextCompat.getColor(this, R.color.blue_action))
                .show()
        }
    }

    // ---------------------------------------------------------------- Lote 4.4 · SearchView

    /** D4.3: el SearchView es el de AppCompat, igual que en app:actionViewClass. */
    private fun configurarBusqueda(menu: Menu) {
        val buscador = menu.findItem(R.id.action_buscar).actionView as SearchView
        buscador.queryHint = getString(R.string.hint_buscar)

        buscador.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            // Al pulsar buscar en el teclado no hay nada extra que hacer: ya se filtró al escribir
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                textoBusqueda = newText.orEmpty()
                // Se filtran las pestañas de nivel que ya existen; las demás leen textoBusqueda al crearse
                for (fragment in supportFragmentManager.fragments) {
                    if (fragment is NivelFragment) fragment.filtrar(textoBusqueda)
                }
                return true
            }
        })
    }

    // ---------------------------------------------------------------- Lote 3.3 · Fecha y hora

    private fun abrirFechaHora() {
        @Suppress("DEPRECATION") // startActivityForResult es el mecanismo visto en clase
        startActivityForResult(Intent(this, FechaHoraActivity::class.java), CODIGO_FECHA_HORA)
    }

    /**
     * Lote C.17 · Abre el mapa del campus con la fecha y el horario ya elegidos, para que muestre lo
     * mismo que la lista. Sin horario no hay disponibilidad que mostrar.
     */
    private fun abrirMapa() {
        if (fecha == null || hora == null) {
            Snackbar.make(binding.root, R.string.msg_elige_fecha_primero, Snackbar.LENGTH_LONG).show()
            return
        }
        val intent = Intent(this, MapaCampusActivity::class.java)
        intent.putExtra(Extras.FECHA, fecha)
        intent.putExtra(Extras.HORA, hora)
        intent.putExtra(Extras.HORAS, horas)
        @Suppress("DEPRECATION") // startActivityForResult es el mecanismo visto en clase
        startActivityForResult(intent, CODIGO_MAPA)
    }

    /**
     * Recibe la fecha, la hora y la duración elegidas en FechaHoraActivity.
     * Lote C.17: también el cajón elegido en el mapa, que se toma igual que si se tocara en la lista.
     */
    @Deprecated("Se conserva startActivityForResult, que es el mecanismo visto en clase")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CODIGO_MAPA && resultCode == RESULT_OK && data != null) {
            val cajon = Cajon(
                clave = data.getStringExtra(Extras.LUGAR).orEmpty(),
                nivel = data.getIntExtra(Extras.NIVEL, 0),
                zona = data.getStringExtra(Extras.ZONA).orEmpty(),
                lote = data.getStringExtra(Extras.LOTE).orEmpty(),
                disponible = true // El detalle acaba de revisar que sigue libre
            )
            if (cajon.clave.isNotEmpty()) elegirCajon(cajon)
            return
        }
        if (requestCode == CODIGO_FECHA_HORA && resultCode == RESULT_OK && data != null) {
            fecha = data.getStringExtra(Extras.FECHA)
            hora = data.getStringExtra(Extras.HORA)
            horas = data.getIntExtra(Extras.HORAS, 0)
            mostrarFechaHora()
            // Lote C.8: con otro horario cambia qué cajones están libres, así que el cajón
            // elegido antes puede ya no estarlo; se elige de nuevo sobre la lista recalculada
            limpiarSeleccion()
            recargarCajones()
        }
    }

    private fun mostrarFechaHora() {
        val fechaElegida = fecha
        val horaElegida = hora
        if (fechaElegida == null || horaElegida == null) {
            binding.tvFechaHoraElegida.setText(R.string.sin_fecha_hora)
            return
        }
        val duracion = resources.getQuantityString(R.plurals.duracion_horas, horas, horas)
        binding.tvFechaHoraElegida.text =
            getString(R.string.formato_fecha_hora_elegida, fechaElegida, horaElegida, duracion)
    }

    // ---------------------------------------------------------------- Lote 3.1 · ProgressBar

    /**
     * ProgressBar horizontal. Un hilo secundario avanza la barra de 10 en 10 cada medio segundo.
     * Las vistas sólo se tocan dentro de runOnUiThread (D3.1). Desde la Fase 4 la búsqueda oculta
     * y vuelve a mostrar las pestañas de cajones; «Actualizar lista» del menú también la llama.
     */
    private fun buscarCajones() {
        // Si ya hay una búsqueda en curso (el botón está desactivado), no se arranca otra
        if (!binding.btnBuscarCajones.isEnabled) return
        binding.btnBuscarCajones.isEnabled = false

        limpiarSeleccion()
        binding.vpNiveles.visibility = View.INVISIBLE
        binding.pbBusqueda.progress = 0
        binding.tvPorcentaje.text = getString(R.string.formato_porcentaje, 0)
        binding.pbBusqueda.visibility = View.VISIBLE
        binding.tvPorcentaje.visibility = View.VISIBLE

        Thread(Runnable {
            var progreso = 0
            while (progreso < 100) {
                Thread.sleep(PAUSA_BUSQUEDA_MS)
                progreso += PASO_BUSQUEDA
                val valor = progreso // Copia fija para el bloque que corre en el hilo principal
                runOnUiThread {
                    binding.pbBusqueda.progress = valor
                    binding.tvPorcentaje.text = getString(R.string.formato_porcentaje, valor)
                }
            }
            runOnUiThread {
                // D3.2: INVISIBLE conserva el espacio de la barra, así la lista no brinca
                binding.pbBusqueda.visibility = View.INVISIBLE
                binding.tvPorcentaje.visibility = View.INVISIBLE
                binding.vpNiveles.visibility = View.VISIBLE
                // Lote C.7: al terminar la búsqueda se vuelven a leer los cajones de Firestore
                recargarCajones()
                binding.btnBuscarCajones.isEnabled = true
            }
        }).start()
    }

    /**
     * Lote C.7 · Vuelve a leer de Firestore los cajones de las pestañas de nivel que ya existen.
     * Lote C.8: también sus ocupaciones, con la fecha y el horario elegidos en ese momento.
     * Lote C.10: la llama MisReservasFragment al cancelar, porque el cajón vuelve a quedar libre.
     */
    fun recargarCajones() {
        for (fragment in supportFragmentManager.fragments) {
            if (fragment is NivelFragment) fragment.cargarCajones()
        }
    }

    // ---------------------------------------------------------------- Fase 2 · Apartar

    private fun apartarLugar() {
        val cajon = cajonElegido
        if (cajon == null) {
            // D2.2: el Snackbar siempre recibe binding.root
            Snackbar.make(binding.root, R.string.msg_selecciona_lugar, Snackbar.LENGTH_SHORT).show()
            return
        }

        // Lote 3.3: la fecha y la hora no son constantes; sin ellas no se aparta
        if (fecha == null || hora == null) {
            Snackbar.make(binding.root, R.string.msg_elige_fecha_hora, Snackbar.LENGTH_SHORT).show()
            return
        }

        // Lote C.6: la reserva siempre referencia un vehículo de la cuenta
        if (vehiculoElegido == null) {
            Snackbar.make(binding.root, R.string.msg_registra_vehiculo, Snackbar.LENGTH_LONG).show()
            return
        }

        // D2.7: AlertDialog de AppCompat, para que respete Theme.MiLugar.
        // Un solo botón de cada tipo: positivo, negativo y neutral.
        AlertDialog.Builder(this)
            .setTitle(R.string.dlg_apartar_titulo)
            .setMessage(getString(R.string.dlg_apartar_mensaje, cajon.clave))
            .setPositiveButton(R.string.accion_si) { _, _ -> confirmarApartado(cajon) }
            .setNegativeButton(R.string.accion_no) { _, _ ->
                Snackbar.make(binding.root, R.string.msg_no_se_aparto, Snackbar.LENGTH_SHORT).show()
            }
            // null: el botón sólo cierra el diálogo
            .setNeutralButton(R.string.accion_recordar_despues, null)
            .show()
    }

    /**
     * Botón positivo del diálogo. La solicitud del permiso de notificaciones es asíncrona: si
     * falta, se pide y el apartado termina en onRequestPermissionsResult(), con la respuesta que
     * haya dado el usuario. Así el diálogo del permiso no queda encimado con la confirmación.
     */
    private fun confirmarApartado(cajon: Cajon) {
        reservaPendiente = crearIntentConfirmacion(cajon)
        if (Notificaciones.tienePermiso(this)) {
            terminarApartado()
        } else {
            Notificaciones.pedirPermiso(this)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == Notificaciones.CODIGO_PERMISO) {
            // Concedido o negado, la reserva continúa; sin permiso sólo no hay aviso (D2.5)
            terminarApartado()
        }
    }

    /**
     * Lote 5.4 · Guarda la reserva en Firestore y, sólo si se guardó, lanza la notificación (si
     * hay permiso) y abre la confirmación con los mismos datos.
     *
     * Lote C.9: se guarda con una transacción que revisa antes que nadie más tenga ese cajón en un
     * horario que se cruce (DC.1). Si alguien lo ganó, no se guarda nada y la lista se recalcula.
     */
    private fun terminarApartado() {
        val intent = reservaPendiente ?: return
        reservaPendiente = null

        // Lote 5.6: toda escritura ocurre con sesión iniciada y con el UID de la cuenta actual
        val uid = AuthRepository.uidActual()
        if (uid == null) {
            Snackbar.make(binding.root, R.string.msg_sin_sesion, Snackbar.LENGTH_LONG).show()
            return
        }

        val reserva = Reserva(
            folio = intent.getStringExtra(Extras.FOLIO).orEmpty(),
            uid = uid,
            cajon = intent.getStringExtra(Extras.LUGAR).orEmpty(),
            nivel = intent.getIntExtra(Extras.NIVEL, 0),
            fecha = intent.getStringExtra(Extras.FECHA).orEmpty(),
            horaInicio = intent.getStringExtra(Extras.HORA).orEmpty(),
            horas = intent.getIntExtra(Extras.HORAS, 0),
            placa = intent.getStringExtra(Extras.PLACA).orEmpty(),
            estado = Reserva.ESTADO_ACTIVA
        )

        // Lote C.9: el horario en minutos, igual que los bloques de la ocupación (DC.6)
        val inicio = Ocupacion.minutosDe(reserva.horaInicio)
        if (inicio < 0) {
            Snackbar.make(binding.root, R.string.msg_reserva_error, Snackbar.LENGTH_LONG).show()
            return
        }
        val fin = Ocupacion.finDe(inicio, reserva.horas)

        binding.btnApartarLugar.isEnabled = false // Evita guardar dos veces mientras responde
        ReservaRepository.apartar(reserva, inicio, fin) { resultado ->
            binding.btnApartarLugar.isEnabled = true
            // D5.7: la respuesta llega aquí, después; la app no se cierra si falla
            when (resultado) {
                ReservaRepository.Resultado.GUARDADA -> {
                    AvisoRepository.registrarDeReserva(reserva, Aviso.TIPO_RESERVA_CONFIRMADA)
                    Notificaciones.notificarReserva(this, reserva.cajon, reserva.horaInicio, reserva.folio, intent)
                    reservaEnviada = true
                    startActivity(intent)
                }
                ReservaRepository.Resultado.OCUPADO -> {
                    Snackbar.make(binding.root, R.string.msg_lugar_recien_ocupado, Snackbar.LENGTH_LONG).show()
                    limpiarSeleccion()
                    recargarCajones()
                }
                ReservaRepository.Resultado.ERROR -> {
                    Snackbar.make(binding.root, R.string.msg_reserva_error, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun crearIntentConfirmacion(cajon: Cajon): Intent {
        // Sólo se usan las claves de Extras, nunca literales (D2.3)
        val intent = Intent(this, ConfirmacionActivity::class.java)
        intent.putExtra(Extras.LUGAR, cajon.clave)
        // Lote 4.3: nivel y zona llegan con el modelo Cajon
        intent.putExtra(Extras.NIVEL, cajon.nivel)
        intent.putExtra(Extras.ZONA, cajon.zona)
        // Lote 4.6: la placa del vehículo elegido en el Spinner. Lote C.6: ya es uno de la cuenta
        intent.putExtra(Extras.PLACA, vehiculoElegido.orEmpty())
        // Lote 3.3: elegidas en FechaHoraActivity
        intent.putExtra(Extras.FECHA, fecha)
        intent.putExtra(Extras.HORA, hora)
        intent.putExtra(Extras.HORAS, horas)
        intent.putExtra(Extras.FOLIO, generarFolio())
        return intent
    }

    /**
     * Folio con formato MLG-AAAA-NNNN. Sin persistencia no hay forma de llevar un consecutivo
     * real, así que NNNN es aleatorio; en la Fase 5 el folio identifica el documento en Firestore.
     */
    private fun generarFolio(): String {
        val anio = Calendar.getInstance().get(Calendar.YEAR)
        val numero = (1..9999).random()
        return getString(R.string.formato_folio, anio, numero)
    }

    override fun onRestart() {
        super.onRestart()
        // Al volver con atrás desde la confirmación, no dejar elegido un cajón que ya se apartó.
        // Al volver de FechaHoraActivity la limpia onActivityResult() sólo si cambió el horario.
        if (reservaEnviada) {
            reservaEnviada = false
            limpiarSeleccion()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        /** Búsqueda simulada: 10 pasos de 10 % cada medio segundo, 5 s en total. */
        private const val PASO_BUSQUEDA = 10
        private const val PAUSA_BUSQUEDA_MS = 500L

        /** Identifica la respuesta de FechaHoraActivity en onActivityResult. */
        private const val CODIGO_FECHA_HORA = 3001

        /** Lote C.17 · Identifica la respuesta de MapaCampusActivity (el cajón elegido en el mapa). */
        private const val CODIGO_MAPA = 3006
    }
}
