package com.buap.reboot.presentacion.carrito

import com.buap.reboot.dominio.modelo.Articulo

data class EstadoCarrito(
    val cargando: Boolean = false,
    val articulos: List<Articulo> = emptyList(),
    val idsSeleccionados: Set<Long> = emptySet(),
    val cantidadesSeleccionadas: Map<Long, Int> = emptyMap(),
    val error: String? = null
) {
    val totalSeleccionado: Double get() = articulos
        .filter { it.id in idsSeleccionados }
        .sumOf { it.precio * (cantidadesSeleccionadas[it.id] ?: 1) }
    val haySeleccionados: Boolean get() = idsSeleccionados.isNotEmpty()
}
