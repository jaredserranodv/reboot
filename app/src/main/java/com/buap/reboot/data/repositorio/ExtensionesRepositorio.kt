package com.buap.reboot.data.repositorio

import com.buap.reboot.data.bd.entidades.ArticuloEntity
import com.buap.reboot.dominio.modelo.Articulo
import com.buap.reboot.dominio.modelo.EstadoArticulo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

/**
 * Los casos de uso y ViewModels de presentacion son sincronos (no suspend), asi que las
 * operaciones de Room se despachan a IO y se esperan aqui para no cambiar esas firmas.
 */
fun <T> enIO(bloque: suspend () -> T): T = runBlocking(Dispatchers.IO) { bloque() }

fun ArticuloEntity.aDominio() = Articulo(
    id = id,
    idVendedor = idVendedor,
    titulo = titulo,
    descripcion = descripcion,
    categoria = categoria,
    precio = precio,
    estadoArticulo = EstadoArticulo.desdeEtiqueta(estadoArticulo),
    ciudad = ciudad,
    fechaPublicacion = fechaPublicacion,
    rutasImagenes = rutasImagenes?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList(),
    disponible = disponible,
    cantidadDisponible = cantidadDisponible
)
