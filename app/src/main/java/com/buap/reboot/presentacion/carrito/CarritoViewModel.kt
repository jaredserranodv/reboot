package com.buap.reboot.presentacion.carrito

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buap.reboot.dominio.casosUso.ObtenerCarritoCasoUso
import com.buap.reboot.dominio.casosUso.ObtenerSesionActualCasoUso
import com.buap.reboot.dominio.casosUso.QuitarDelCarritoCasoUso

class CarritoViewModel(
    private val obtenerCarritoCasoUso: ObtenerCarritoCasoUso,
    private val quitarDelCarritoCasoUso: QuitarDelCarritoCasoUso,
    private val obtenerSesionActualCasoUso: ObtenerSesionActualCasoUso
) : ViewModel() {

    private val _estado = MutableLiveData(EstadoCarrito())
    val estado: LiveData<EstadoCarrito> = _estado

    fun cargar() {
        val idUsuario = obtenerSesionActualCasoUso.ejecutar()?.id
        if (idUsuario == null) {
            _estado.value = EstadoCarrito(error = "No hay sesion activa")
            return
        }
        _estado.value = EstadoCarrito(cargando = true)
        _estado.value = EstadoCarrito(articulos = obtenerCarritoCasoUso.ejecutar(idUsuario))
    }

    fun quitar(idArticulo: Long) {
        val idUsuario = obtenerSesionActualCasoUso.ejecutar()?.id ?: return
        quitarDelCarritoCasoUso.ejecutar(idUsuario, idArticulo)
        cargar()
    }
}
