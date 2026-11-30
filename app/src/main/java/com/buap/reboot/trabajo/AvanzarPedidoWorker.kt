package com.buap.reboot.trabajo

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.buap.reboot.AplicacionReboot
import com.buap.reboot.nucleo.Resultado

/** Avanza un pedido un paso y, si no llego a ENTREGADA, se vuelve a encolar para el siguiente paso. */
class AvanzarPedidoWorker(contexto: Context, parametros: WorkerParameters) : CoroutineWorker(contexto, parametros) {

    override suspend fun doWork(): Result {
        val idTransaccion = inputData.getLong(CLAVE_ID_TRANSACCION, -1L)
        if (idTransaccion == -1L) return Result.failure()

        val inyector = (applicationContext as AplicacionReboot).inyector
        val resultado = inyector.avanzarEstadoPedidoCasoUso.ejecutar(idTransaccion)

        return when (resultado) {
            is Resultado.Error -> Result.success() // ya estaba entregado o no existe: nada mas que hacer
            is Resultado.Exito -> {
                val avance = resultado.datos
                NotificacionesPedido.mostrar(applicationContext, idTransaccion, avance.nuevoEstado, avance.tituloArticulo)
                if (!avance.esEstadoFinal) {
                    ProgramadorSeguimientoPedido.programarSiguienteAvance(applicationContext, idTransaccion)
                }
                Result.success()
            }
        }
    }
}
