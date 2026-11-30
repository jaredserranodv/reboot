package com.buap.reboot.presentacion.busqueda

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buap.reboot.dominio.casosUso.ObtenerBusquedasRecientesCasoUso
import com.buap.reboot.dominio.casosUso.RegistrarBusquedaRecienteCasoUso

class BuscarViewModel(
    private val obtenerBusquedasRecientesCasoUso: ObtenerBusquedasRecientesCasoUso,
    private val registrarBusquedaRecienteCasoUso: RegistrarBusquedaRecienteCasoUso
) : ViewModel() {

    private val _estado = MutableLiveData(EstadoBuscar())
    val estado: LiveData<EstadoBuscar> = _estado

    fun cargar() {
        _estado.value = EstadoBuscar(busquedasRecientes = obtenerBusquedasRecientesCasoUso.ejecutar())
    }

    fun registrarBusqueda(texto: String) {
        if (texto.isBlank()) return
        registrarBusquedaRecienteCasoUso.ejecutar(texto)
        cargar()
    }
}
