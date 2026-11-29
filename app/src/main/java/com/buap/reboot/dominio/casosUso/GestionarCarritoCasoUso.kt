package com.buap.reboot.dominio.casosUso

import com.buap.reboot.dominio.modelo.Articulo
import com.buap.reboot.dominio.repositorio.RepositorioCarrito

class ObtenerCarritoCasoUso(private val repositorioCarrito: RepositorioCarrito) {
    fun ejecutar(idUsuario: Long): List<Articulo> = repositorioCarrito.obtener(idUsuario)
}

class AgregarAlCarritoCasoUso(private val repositorioCarrito: RepositorioCarrito) {
    fun ejecutar(idUsuario: Long, idArticulo: Long) = repositorioCarrito.agregar(idUsuario, idArticulo)
}

class QuitarDelCarritoCasoUso(private val repositorioCarrito: RepositorioCarrito) {
    fun ejecutar(idUsuario: Long, idArticulo: Long) = repositorioCarrito.quitar(idUsuario, idArticulo)
}

class VaciarCarritoCasoUso(private val repositorioCarrito: RepositorioCarrito) {
    fun ejecutar(idUsuario: Long) = repositorioCarrito.vaciar(idUsuario)
}
