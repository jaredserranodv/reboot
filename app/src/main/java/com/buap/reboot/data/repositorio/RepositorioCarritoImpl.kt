package com.buap.reboot.data.repositorio

import com.buap.reboot.data.bd.entidades.CarritoEntity
import com.buap.reboot.data.dao.CarritoDao
import com.buap.reboot.dominio.modelo.Articulo
import com.buap.reboot.dominio.repositorio.RepositorioCarrito

class RepositorioCarritoImpl(private val carritoDao: CarritoDao) : RepositorioCarrito {

    override fun obtener(idUsuario: Long): List<Articulo> =
        enIO { carritoDao.obtenerArticulos(idUsuario) }.map { it.aDominio() }

    override fun agregar(idUsuario: Long, idArticulo: Long) {
        enIO { carritoDao.agregar(CarritoEntity(idUsuario, idArticulo)) }
    }

    override fun quitar(idUsuario: Long, idArticulo: Long) {
        enIO { carritoDao.quitar(idUsuario, idArticulo) }
    }

    override fun vaciar(idUsuario: Long) {
        enIO { carritoDao.vaciar(idUsuario) }
    }
}
