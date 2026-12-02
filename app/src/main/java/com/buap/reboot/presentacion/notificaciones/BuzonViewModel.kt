package com.buap.reboot.presentacion.notificaciones

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import com.buap.reboot.dominio.casosUso.MarcarNotificacionLeidaCasoUso
import com.buap.reboot.dominio.casosUso.ObtenerNotificacionesCasoUso
import com.buap.reboot.dominio.casosUso.ObtenerSesionActualCasoUso

class BuzonViewModel(
    obtenerNotificacionesCasoUso: ObtenerNotificacionesCasoUso,
    private val marcarNotificacionLeidaCasoUso: MarcarNotificacionLeidaCasoUso,
    obtenerSesionActualCasoUso: ObtenerSesionActualCasoUso
) : ViewModel() {

    private val _estado = MediatorLiveData(EstadoBuzon())
    val estado: LiveData<EstadoBuzon> = _estado

    init {
        val idUsuario = obtenerSesionActualCasoUso.ejecutar()?.id
        if (idUsuario == null) {
            _estado.value = EstadoBuzon(cargando = false, error = "No hay sesion activa")
        } else {
            // La fuente es un LiveData respaldado por Room: se re-emite sola cuando cambia la
            // tabla notificaciones (nueva notificacion, marcar leida, etc.), sin recargar la pantalla.
            _estado.addSource(obtenerNotificacionesCasoUso.observar(idUsuario)) { notificaciones ->
                _estado.value = EstadoBuzon(cargando = false, notificaciones = notificaciones)
            }
        }
    }

    fun marcarComoLeida(idNotificacion: Long) {
        marcarNotificacionLeidaCasoUso.ejecutar(idNotificacion)
    }
}
