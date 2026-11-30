package com.buap.reboot.presentacion.seguimientoPedido

import com.buap.reboot.dominio.modelo.SeguimientoPedido

data class EstadoSeguimientoPedido(
    val cargando: Boolean = true,
    val seguimiento: SeguimientoPedido? = null,
    val error: String? = null
)
