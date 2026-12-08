package com.escom.milugar.util

import android.annotation.SuppressLint
import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.escom.milugar.R

/**
 * Canal, permiso y construcción del aviso de reserva confirmada (Lote 2.5).
 *
 * Decisiones que respeta: D2.4 (PendingIntent inmutable), D2.5 (permiso en Android 13+),
 * D2.6 (el canal se crea antes de notify) y D2.8 (identificadores constantes).
 */
object Notificaciones {
    const val CANAL_RESERVAS = "canal_reservas"
    const val ID_RESERVA_CONFIRMADA = 1001

    /** Código con el que se identifica la respuesta de la solicitud de permiso. */
    const val CODIGO_PERMISO = 2001

    private const val TAG = "Notificaciones"

    /** En Android 12 o anterior el permiso no existe: se considera concedido. */
    fun tienePermiso(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    /**
     * Pide el permiso en tiempo de ejecución (D2.5). La respuesta no llega aquí: llega después a
     * onRequestPermissionsResult() de la Activity, con el código CODIGO_PERMISO.
     */
    fun pedirPermiso(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                CODIGO_PERMISO
            )
        }
    }

    /** Registra el canal de reservas. Registrarlo varias veces no tiene efecto (D2.6). */
    @SuppressLint("ObsoleteSdkInt") // Lote C.16: la condición se conserva a propósito, ver abajo
    fun crearCanal(context: Context) {
        // minSdk es 27, así que la condición siempre se cumple; se conserva porque el reporte la documenta
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_RESERVAS,
                context.getString(R.string.notif_canal_nombre),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            canal.description = context.getString(R.string.notif_canal_descripcion)
            canal.enableLights(true)
            canal.lightColor = ContextCompat.getColor(context, R.color.blue_action)
            canal.enableVibration(true)

            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(canal)
        }
    }

    /**
     * Manda el aviso de reserva confirmada. Al tocarlo se abre la confirmación con los mismos
     * datos que [intentConfirmacion]. Si no hay permiso, no notifica y sólo registra un aviso:
     * la reserva sigue su curso (D2.5).
     */
    fun notificarReserva(
        context: Context,
        lugar: String,
        horario: String,
        folio: String,
        intentConfirmacion: Intent
    ) {
        // 1. Permiso
        if (!tienePermiso(context)) {
            Log.w(TAG, "Sin permiso POST_NOTIFICATIONS: la reserva $folio se registró sin aviso")
            return
        }

        // 2. El canal va antes de notificar, o la primera notificación no llega (D2.6)
        crearCanal(context)

        // 3. Copia del Intent de la confirmación, en una tarea nueva y limpia
        val intent = Intent(intentConfirmacion)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        // 4. D2.4: FLAG_IMMUTABLE. Se suma FLAG_UPDATE_CURRENT para que una segunda reserva no
        //    reutilice los extras (y el folio) del PendingIntent anterior
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // 5. El aviso
        val notificacion = NotificationCompat.Builder(context, CANAL_RESERVAS)
            .setSmallIcon(R.drawable.ic_logo_notificacion)
            .setContentTitle(context.getString(R.string.notif_reserva_titulo))
            .setContentText(context.getString(R.string.notif_reserva_texto, lugar, horario, folio))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // 6. Identificador constante, nunca notify(1, ...) (D2.8)
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(ID_RESERVA_CONFIRMADA, notificacion)
    }
}
