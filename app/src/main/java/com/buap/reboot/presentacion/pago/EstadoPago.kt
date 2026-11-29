package com.buap.reboot.presentacion.pago

import com.buap.reboot.dominio.modelo.Articulo
import com.buap.reboot.dominio.modelo.MetodoPago

data class EstadoPago(
    val cargando: Boolean = false,
    val articulo: Articulo? = null,
    val articulosCarrito: List<Articulo> = emptyList(),
    val esCarrito: Boolean = false,
    val direccionPredeterminada: String? = null,
    val metodosGuardados: List<MetodoPago> = emptyList(),
    val metodoSeleccionadoId: Long? = null,
    val error: String? = null,
    val pagoConfirmado: Boolean = false,
    val idTransaccionConfirmada: Long = 0L
) {
    val tituloResumen: String get() = if (esCarrito) "${articulosCarrito.size} articulos" else articulo?.titulo.orEmpty()
    val totalPagar: Double get() = if (esCarrito) articulosCarrito.sumOf { it.precio } else articulo?.precio ?: 0.0
    val usaTarjetaNueva: Boolean get() = metodoSeleccionadoId == null
}
