package com.buap.reboot.dominio.casosUso

import androidx.lifecycle.LiveData
import com.buap.reboot.dominio.modelo.Notificacion
import com.buap.reboot.dominio.repositorio.RepositorioNotificaciones

class ObtenerNotificacionesCasoUso(
    private val repositorioNotificaciones: RepositorioNotificaciones
) {
    fun observar(idUsuario: Long): LiveData<List<Notificacion>> =
        repositorioNotificaciones.observarPorUsuario(idUsuario)
}
