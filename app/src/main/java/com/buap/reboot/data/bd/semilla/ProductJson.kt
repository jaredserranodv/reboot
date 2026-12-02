package com.buap.reboot.data.bd.semilla

/** Mapea un elemento de assets/products.json, antes de convertirse en [com.buap.reboot.data.bd.entidades.ArticuloEntity]. */
data class ProductJson(
    val id: Int,
    val titulo: String,
    // TODO: ArticuloEntity no tiene un campo equivalente a "marca"; se descarta hasta que se decida agregarlo al modelo.
    val marca: String,
    val categoria: String,
    val precio: Double,
    val descripcion: String,
    val imagenPrincipal: String,
    val imagenesExtra: List<String> = emptyList()
)
