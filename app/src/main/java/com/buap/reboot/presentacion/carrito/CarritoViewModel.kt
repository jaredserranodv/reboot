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
        val anterior = _estado.value
        val articulos = obtenerCarritoCasoUso.ejecutar(idUsuario)

        // Los articulos ya conocidos conservan su marca de seleccion (persiste entre pestanas);
        // los que recien aparecen en el carrito inician seleccionados por default.
        val idsConocidos = anterior?.articulos?.map { it.id }?.toSet() ?: emptySet()
        val seleccionAnterior = anterior?.idsSeleccionados ?: emptySet()
        val idsSeleccionados = articulos.map { it.id }
            .filter { id -> if (id in idsConocidos) id in seleccionAnterior else true }
            .toSet()

        // Igual que la seleccion: la cantidad elegida se conserva entre pestanas, acotada
        // al stock actual del articulo por si cambio desde la ultima carga.
        val cantidadAnterior = anterior?.cantidadesSeleccionadas ?: emptyMap()
        val cantidadesSeleccionadas = articulos.associate { articulo ->
            val previa = cantidadAnterior[articulo.id] ?: 1
            articulo.id to previa.coerceIn(1, articulo.cantidadDisponible)
        }

        _estado.value = EstadoCarrito(
            articulos = articulos,
            idsSeleccionados = idsSeleccionados,
            cantidadesSeleccionadas = cantidadesSeleccionadas
        )
    }

    fun alternarSeleccion(idArticulo: Long) {
        val actual = _estado.value ?: return
        val nuevos = if (idArticulo in actual.idsSeleccionados) {
            actual.idsSeleccionados - idArticulo
        } else {
            actual.idsSeleccionados + idArticulo
        }
        _estado.value = actual.copy(idsSeleccionados = nuevos)
    }

    fun incrementarCantidad(idArticulo: Long) {
        val actual = _estado.value ?: return
        val articulo = actual.articulos.find { it.id == idArticulo } ?: return
        val actualCantidad = actual.cantidadesSeleccionadas[idArticulo] ?: 1
        if (actualCantidad >= articulo.cantidadDisponible) return
        _estado.value = actual.copy(
            cantidadesSeleccionadas = actual.cantidadesSeleccionadas + (idArticulo to actualCantidad + 1)
        )
    }

    fun decrementarCantidad(idArticulo: Long) {
        val actual = _estado.value ?: return
        val actualCantidad = actual.cantidadesSeleccionadas[idArticulo] ?: 1
        if (actualCantidad <= 1) return
        _estado.value = actual.copy(
            cantidadesSeleccionadas = actual.cantidadesSeleccionadas + (idArticulo to actualCantidad - 1)
        )
    }

    fun quitar(idArticulo: Long) {
        val idUsuario = obtenerSesionActualCasoUso.ejecutar()?.id ?: return
        quitarDelCarritoCasoUso.ejecutar(idUsuario, idArticulo)
        cargar()
    }
}
