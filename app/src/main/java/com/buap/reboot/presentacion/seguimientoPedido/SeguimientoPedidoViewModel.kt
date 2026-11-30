package com.buap.reboot.presentacion.seguimientoPedido

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buap.reboot.dominio.casosUso.ObtenerEstadoPedidoCasoUso
import com.buap.reboot.nucleo.Resultado

class SeguimientoPedidoViewModel(
    private val obtenerEstadoPedidoCasoUso: ObtenerEstadoPedidoCasoUso
) : ViewModel() {

    private val _estado = MutableLiveData(EstadoSeguimientoPedido())
    val estado: LiveData<EstadoSeguimientoPedido> = _estado

    fun cargar(idTransaccion: Long) {
        _estado.value = EstadoSeguimientoPedido(cargando = true)
        _estado.value = when (val resultado = obtenerEstadoPedidoCasoUso.ejecutar(idTransaccion)) {
            is Resultado.Exito -> EstadoSeguimientoPedido(cargando = false, seguimiento = resultado.datos)
            is Resultado.Error -> EstadoSeguimientoPedido(cargando = false, error = resultado.mensaje)
        }
    }
}
