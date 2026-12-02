package com.buap.reboot.dominio.repositorio

import androidx.lifecycle.LiveData
import com.buap.reboot.dominio.modelo.Notificacion

interface RepositorioNotificaciones {
    fun observarPorUsuario(idUsuario: Long): LiveData<List<Notificacion>>
    fun marcarComoLeida(idNotificacion: Long)
    fun registrar(notificacion: Notificacion): Long
}
