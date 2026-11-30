package com.buap.reboot.dominio.modelo

data class SeguimientoPedido(
    val articulo: Articulo,
    val estado: EstadoTransaccion,
    val fechaEntregaEstimada: String,
    val totalPagado: Double
)
