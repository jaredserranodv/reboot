package com.buap.reboot.dominio.repositorio

import com.buap.reboot.dominio.modelo.Articulo

interface RepositorioCarrito {
    fun obtener(idUsuario: Long): List<Articulo>
    fun agregar(idUsuario: Long, idArticulo: Long)
    fun quitar(idUsuario: Long, idArticulo: Long)
    fun vaciar(idUsuario: Long)
}
