package com.buap.reboot.dominio.modelo

data class Articulo(
    val id: Long,
    val idVendedor: Long,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val precio: Double,
    val estadoArticulo: EstadoArticulo,
    val ciudad: String,
    val fechaPublicacion: String,
    val rutasImagenes: List<String> = emptyList(),
    val disponible: Boolean = true,
    val cantidadDisponible: Int = 1
)

/** Foto de portada: la primera de la lista, usada en todas las miniaturas (grids, carrito, etc.). */
val Articulo.fotoPrincipal: String? get() = rutasImagenes.firstOrNull()
