package com.buap.reboot.trabajo

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.buap.reboot.R
import com.buap.reboot.dominio.modelo.EstadoTransaccion

private const val CANAL_PEDIDOS = "canal_pedidos"

/** Centraliza el canal y el formato de las notificaciones locales de seguimiento de pedido. */
object NotificacionesPedido {

    fun crearCanal(contexto: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val canal = NotificationChannel(
            CANAL_PEDIDOS,
            "Seguimiento de pedidos",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        contexto.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    fun mostrar(contexto: Context, idTransaccion: Long, estado: EstadoTransaccion, tituloArticulo: String) {
        val mensaje = when (estado) {
            EstadoTransaccion.PREPARANDO -> "Estamos preparando tu pedido de \"$tituloArticulo\""
            EstadoTransaccion.EN_CAMINO -> "Tu pedido de \"$tituloArticulo\" esta en camino"
            EstadoTransaccion.ENTREGADA -> "Tu pedido de \"$tituloArticulo\" fue entregado"
            else -> return
        }
        val notificacion = NotificationCompat.Builder(contexto, CANAL_PEDIDOS)
            .setSmallIcon(R.drawable.ic_camion)
            .setContentTitle("Actualizacion de tu pedido")
            .setContentText(mensaje)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        // El usuario puede no haber otorgado el permiso de notificaciones (API 33+); sin el permiso
        // notify() lanza SecurityException, y no vale la pena tumbar el worker por eso.
        try {
            NotificationManagerCompat.from(contexto).notify(idTransaccion.toInt(), notificacion)
        } catch (e: SecurityException) {
            // Sin permiso: la notificacion simplemente no se muestra, el estado ya quedo guardado.
        }
    }
}
