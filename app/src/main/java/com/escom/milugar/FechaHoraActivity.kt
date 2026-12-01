package com.escom.milugar

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.escom.milugar.databinding.ActivityFechaHoraBinding
import com.escom.milugar.util.Extras
import java.util.Calendar

/**
 * Fecha, hora de entrada y duración de la reserva.
 *
 * Lote 3.2: SeekBar de duración. Lote 3.3: DatePickerDialog y TimePickerDialog.
 * Lote 3.4: CalendarView acotado al semestre.
 *
 * Se abre desde SeleccionLugarActivity con startActivityForResult y regresa con
 * Extras.FECHA, Extras.HORA y Extras.HORAS (ida y vuelta).
 */
class FechaHoraActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFechaHoraBinding

    // D3.3: java.util.Calendar, no android.icu.util.Calendar. MONTH cuenta desde 0
    private val hoy = Calendar.getInstance()

    // Valores elegidos. Empiezan en el día y la hora actuales
    private var anio = hoy.get(Calendar.YEAR)
    private var mes = hoy.get(Calendar.MONTH)
    private var dia = hoy.get(Calendar.DAY_OF_MONTH)
    private var horaEntrada = hoy.get(Calendar.HOUR_OF_DAY)
    private var minutoEntrada = hoy.get(Calendar.MINUTE)

    // Duración en horas, de 1 a 8
    private var horas = HORAS_MINIMAS

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFechaHoraBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.tbFechaHora)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Flecha para regresar

        configurarCalendario()
        configurarDuracion()
        mostrarFecha()
        mostrarDuracion()

        binding.btnElegirFecha.setOnClickListener { elegirFecha() }
        binding.btnElegirHora.setOnClickListener { elegirHora() }
        binding.btnListo.setOnClickListener { devolverResultado() }
    }

    // ---------------------------------------------------------------- Lote 3.3 · DatePicker

    private fun elegirFecha() {
        val selectorFecha = DatePickerDialog(
            this,
            { _, anioElegido, mesElegido, diaElegido ->
                anio = anioElegido
                mes = mesElegido
                dia = diaElegido
                mostrarFecha()
                // El CalendarView muestra el mismo día que se eligió en el diálogo
                binding.cvCalendario.date = milisegundosDe(anio, mes, dia)
            },
            anio, mes, dia
        )
        // No se puede apartar en el pasado ni después de que termina el semestre
        selectorFecha.datePicker.minDate = Calendar.getInstance().timeInMillis
        selectorFecha.datePicker.maxDate = finDelSemestre()
        selectorFecha.show()
    }

    // ---------------------------------------------------------------- Lote 3.3 · TimePicker

    private fun elegirHora() {
        // Último parámetro en true: formato de 24 horas
        TimePickerDialog(
            this,
            { _, horaElegida, minutoElegido ->
                horaEntrada = horaElegida
                minutoEntrada = minutoElegido
                mostrarDuracion() // Muestra la entrada y recalcula la salida
            },
            horaEntrada, minutoEntrada, true
        ).show()
    }

    // ---------------------------------------------------------------- Lote 3.4 · CalendarView

    /**
     * D3.5: los límites se asignan sólo desde Kotlin, en milisegundos. En el XML no se escribe
     * ninguna fecha, para no mezclar los dos formatos.
     */
    private fun configurarCalendario() {
        binding.cvCalendario.maxDate = finDelSemestre()
        binding.cvCalendario.minDate = Calendar.getInstance().timeInMillis

        binding.cvCalendario.setOnDateChangeListener { _, anioElegido, mesElegido, diaElegido ->
            anio = anioElegido
            mes = mesElegido
            dia = diaElegido
            mostrarFecha()
        }
    }

    /** Último día del semestre, en milisegundos. */
    private fun finDelSemestre(): Long {
        val fin = Calendar.getInstance()
        fin.set(FIN_SEMESTRE_ANIO, FIN_SEMESTRE_MES, FIN_SEMESTRE_DIA, 23, 59, 59)
        return fin.timeInMillis
    }

    private fun milisegundosDe(anio: Int, mes: Int, dia: Int): Long {
        val fecha = Calendar.getInstance()
        fecha.set(anio, mes, dia)
        return fecha.timeInMillis
    }

    // ---------------------------------------------------------------- Lote 3.2 · SeekBar

    /** SeekBar con max = 7: el valor leído va de 0 a 7 y se le suma 1. */
    private fun configurarDuracion() {
        binding.sbDuracion.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {

            // Se llama con cada cambio, también mientras se arrastra
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                horas = progress + HORAS_MINIMAS
                mostrarDuracion()
            }

            // El usuario empezó a arrastrar
            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                binding.tvAyudaDuracion.setText(R.string.msg_ayuda_duracion)
            }

            // El usuario soltó la barra: se confirma la duración elegida
            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                binding.tvAyudaDuracion.text =
                    getString(R.string.msg_duracion_confirmada, textoDuracion())
            }
        })
    }

    // ---------------------------------------------------------------- Mostrar y devolver

    private fun mostrarFecha() {
        binding.tvValorFecha.text = textoFecha()
    }

    /** Actualiza la duración, la hora de entrada y la de salida. */
    private fun mostrarDuracion() {
        binding.tvDuracion.text = textoDuracion()
        binding.tvValorEntrada.text = textoHora(horaEntrada, minutoEntrada)

        // La salida puede pasar de medianoche: se toma el residuo entre 24
        val horaSalida = (horaEntrada + horas) % 24
        binding.tvValorSalida.text = textoHora(horaSalida, minutoEntrada)
    }

    /** D3.3: el mes llega desde 0, así que se muestra mes + 1. */
    private fun textoFecha(): String = getString(R.string.formato_fecha, dia, mes + 1, anio)

    /** D3.4: «07 : 05», nunca «7 : 5». */
    private fun textoHora(hora: Int, minuto: Int): String =
        getString(R.string.formato_hora, hora, minuto)

    /** «1 hora» o «4 horas»: getQuantityString elige el singular o el plural. */
    private fun textoDuracion(): String =
        resources.getQuantityString(R.plurals.duracion_horas, horas, horas)

    /** Regresa a la selección de lugar con los valores elegidos (D2.3: sólo claves de Extras). */
    private fun devolverResultado() {
        val datos = Intent()
        datos.putExtra(Extras.FECHA, textoFecha())
        datos.putExtra(Extras.HORA, textoHora(horaEntrada, minutoEntrada))
        datos.putExtra(Extras.HORAS, horas)
        setResult(RESULT_OK, datos)
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish() // Sin setResult: la selección de lugar conserva lo que ya tenía
        return true
    }

    companion object {
        private const val HORAS_MINIMAS = 1

        // Último día del semestre en curso. Ajústenlo al calendario académico oficial del IPN
        private const val FIN_SEMESTRE_ANIO = 2027
        private const val FIN_SEMESTRE_MES = Calendar.JANUARY
        private const val FIN_SEMESTRE_DIA = 22
    }
}
