package com.buap.reboot.dominio.casosUso

import com.buap.reboot.dominio.modelo.EstadoTransaccion
import com.buap.reboot.dominio.modelo.Notificacion
import com.buap.reboot.dominio.modelo.SeguimientoPedido
import com.buap.reboot.dominio.modelo.TipoNotificacion
import com.buap.reboot.dominio.repositorio.RepositorioArticulos
import com.buap.reboot.dominio.repositorio.RepositorioNotificaciones
import com.buap.reboot.dominio.repositorio.RepositorioTransacciones
import com.buap.reboot.nucleo.Resultado
import java.time.LocalDate

/** Resultado de avanzar un pedido un paso: el nuevo estado y los datos minimos para notificar. */
data class AvanceEstadoPedido(
    val idTransaccion: Long,
    val nuevoEstado: EstadoTransaccion,
    val tituloArticulo: String,
    val esEstadoFinal: Boolean
)

private fun mensajePara(estado: EstadoTransaccion, titulo: String): String = when (estado) {
    EstadoTransaccion.PREPARANDO -> "Tu pedido de \"$titulo\" se esta preparando"
    EstadoTransaccion.EN_CAMINO -> "Tu pedido de \"$titulo\" esta en camino"
    EstadoTransaccion.ENTREGADA -> "Tu pedido de \"$titulo\" fue entregado"
    else -> "Tu pedido de \"$titulo\" cambio de estado"
}

/** Avanza un pedido un paso en la simulacion de entrega: CONFIRMADA -> PREPARANDO -> EN_CAMINO -> ENTREGADA. */
class AvanzarEstadoPedidoCasoUso(
    private val repositorioTransacciones: RepositorioTransacciones,
    private val repositorioArticulos: RepositorioArticulos,
    private val repositorioNotificaciones: RepositorioNotificaciones
) {
    fun ejecutar(idTransaccion: Long): Resultado<AvanceEstadoPedido> {
        val transaccion = repositorioTransacciones.obtenerPorId(idTransaccion)
            ?: return Resultado.Error("No se encontro el pedido")
        val siguiente = transaccion.estado.siguiente()
            ?: return Resultado.Error("El pedido ya esta entregado")

        repositorioTransacciones.actualizar(transaccion.copy(estado = siguiente))

        val articulo = repositorioArticulos.obtenerPorId(transaccion.idArticulo)
        val titulo = articulo?.titulo.orEmpty()

        repositorioNotificaciones.registrar(
            Notificacion(
                id = 0,
                idUsuario = transaccion.idComprador,
                tipo = TipoNotificacion.ENVIO,
                titulo = "Actualizacion de pedido",
                mensaje = mensajePara(siguiente, titulo),
                fecha = LocalDate.now().toString(),
                leida = false,
                idArticulo = transaccion.idArticulo
            )
        )

        return Resultado.Exito(
            AvanceEstadoPedido(
                idTransaccion = idTransaccion,
                nuevoEstado = siguiente,
                tituloArticulo = titulo,
                esEstadoFinal = siguiente == EstadoTransaccion.ENTREGADA
            )
        )
    }
}

class ObtenerEstadoPedidoCasoUso(
    private val repositorioTransacciones: RepositorioTransacciones,
    private val repositorioArticulos: RepositorioArticulos
) {
    fun ejecutar(idTransaccion: Long): Resultado<SeguimientoPedido> {
        val transaccion = repositorioTransacciones.obtenerPorId(idTransaccion)
            ?: return Resultado.Error("No se encontro el pedido")
        val articulo = repositorioArticulos.obtenerPorId(transaccion.idArticulo)
            ?: return Resultado.Error("El articulo ya no esta disponible")

        return Resultado.Exito(
            SeguimientoPedido(
                articulo = articulo,
                estado = transaccion.estado,
                fechaEntregaEstimada = transaccion.fechaEntregaEstimada,
                totalPagado = transaccion.totalPagado
            )
        )
    }
}
