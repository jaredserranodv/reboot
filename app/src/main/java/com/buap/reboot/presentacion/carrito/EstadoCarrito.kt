package com.buap.reboot.presentacion.carrito

import com.buap.reboot.dominio.modelo.Articulo

data class EstadoCarrito(
    val cargando: Boolean = false,
    val articulos: List<Articulo> = emptyList(),
    val error: String? = null
)
