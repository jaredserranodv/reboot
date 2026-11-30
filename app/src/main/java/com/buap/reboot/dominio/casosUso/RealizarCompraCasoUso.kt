package com.buap.reboot.dominio.casosUso

import com.buap.reboot.dominio.modelo.ConfiguracionSeguimientoPedido
import com.buap.reboot.dominio.modelo.DatosPago
import com.buap.reboot.dominio.modelo.EstadoTransaccion
import com.buap.reboot.dominio.modelo.Notificacion
import com.buap.reboot.dominio.modelo.Transaccion
import com.buap.reboot.dominio.modelo.TipoNotificacion
import com.buap.reboot.dominio.repositorio.RepositorioArticulos
import com.buap.reboot.dominio.repositorio.RepositorioMetodosPago
import com.buap.reboot.dominio.repositorio.RepositorioNotificaciones
import com.buap.reboot.dominio.repositorio.RepositorioTransacciones
import com.buap.reboot.nucleo.Resultado
import com.buap.reboot.nucleo.Validadores
import java.time.LocalDateTime

/** Pago simulado: no hay procesamiento real, solo validacion de formato y persistencia local. */
class RealizarCompraCasoUso(
    private val repositorioArticulos: RepositorioArticulos,
    private val repositorioTransacciones: RepositorioTransacciones,
    private val repositorioNotificaciones: RepositorioNotificaciones,
    private val repositorioMetodosPago: RepositorioMetodosPago
) {
    fun ejecutar(
        idArticulo: Long,
        idComprador: Long,
        datosPago: DatosPago,
        direccionEnvio: String,
        fecha: String,
        cantidad: Int = 1
    ): Resultado<Transaccion> {
        if (!Validadores.esCvvValido(datosPago.cvv)) {
            return Resultado.Error("CVV invalido")
        }
        when (datosPago) {
            is DatosPago.TarjetaNueva -> {
                if (!Validadores.esNumeroTarjetaValido(datosPago.numeroTarjeta)) {
                    return Resultado.Error("Numero de tarjeta invalido")
                }
                if (!Validadores.esFechaVencimientoValida(datosPago.fechaVencimiento)) {
                    return Resultado.Error("Fecha de vencimiento invalida")
                }
            }
            is DatosPago.TarjetaGuardada -> {
                val perteneceAlUsuario = repositorioMetodosPago.obtenerPorUsuario(idComprador)
                    .any { it.id == datosPago.idMetodoPago }
                if (!perteneceAlUsuario) {
                    return Resultado.Error("Tarjeta guardada invalida")
                }
            }
        }
        if (!Validadores.esCampoNoVacio(direccionEnvio)) {
            return Resultado.Error("La direccion de envio es obligatoria")
        }

        val articulo = repositorioArticulos.obtenerPorId(idArticulo)
            ?: return Resultado.Error("El articulo ya no esta disponible")
        if (!articulo.disponible || cantidad > articulo.cantidadDisponible || cantidad < 1) {
            return Resultado.Error("El articulo ya no esta disponible")
        }

        val transaccion = Transaccion(
            id = 0,
            idArticulo = idArticulo,
            idComprador = idComprador,
            totalPagado = articulo.precio * cantidad,
            estado = EstadoTransaccion.CONFIRMADA,
            fecha = fecha,
            direccionEnvio = direccionEnvio,
            fechaEntregaEstimada = LocalDateTime.now()
                .plusHours(ConfiguracionSeguimientoPedido.HORAS_ENTREGA_ESTIMADA).toString()
        )
        val idTransaccion = repositorioTransacciones.registrar(transaccion)
        val restante = articulo.cantidadDisponible - cantidad
        repositorioArticulos.actualizar(articulo.copy(cantidadDisponible = restante, disponible = restante > 0))

        repositorioNotificaciones.registrar(
            Notificacion(
                id = 0,
                idUsuario = idComprador,
                tipo = TipoNotificacion.PAGO_CONFIRMADO,
                titulo = "Pago confirmado",
                mensaje = "Tu compra de \"${articulo.titulo}\" fue confirmada",
                fecha = fecha,
                leida = false,
                idArticulo = idArticulo
            )
        )

        return Resultado.Exito(transaccion.copy(id = idTransaccion))
    }
}
