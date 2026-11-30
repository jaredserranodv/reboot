package com.buap.reboot.trabajo

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.buap.reboot.dominio.modelo.ConfiguracionSeguimientoPedido
import java.util.concurrent.TimeUnit

const val CLAVE_ID_TRANSACCION = "idTransaccion"

/** Encola (o reemplaza) el siguiente avance automatico de un pedido. Un OneTimeWork que se re-encola
 * a si mismo desde el propio Worker hasta llegar a ENTREGADA, en vez de un PeriodicWork (su intervalo
 * minimo de 15 min no sirve para el ritmo de demo en segundos). */
object ProgramadorSeguimientoPedido {

    fun programarSiguienteAvance(contexto: Context, idTransaccion: Long) {
        val solicitud = OneTimeWorkRequestBuilder<AvanzarPedidoWorker>()
            .setInitialDelay(ConfiguracionSeguimientoPedido.INTERVALO_AVANCE_ESTADO_MS, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(CLAVE_ID_TRANSACCION to idTransaccion))
            .build()

        WorkManager.getInstance(contexto).enqueueUniqueWork(
            nombreTrabajo(idTransaccion),
            ExistingWorkPolicy.REPLACE,
            solicitud
        )
    }

    private fun nombreTrabajo(idTransaccion: Long) = "seguimiento_pedido_$idTransaccion"
}
