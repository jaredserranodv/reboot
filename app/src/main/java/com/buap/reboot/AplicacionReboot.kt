package com.buap.reboot

import android.app.Application
import com.buap.reboot.trabajo.NotificacionesPedido

class AplicacionReboot : Application() {
    val inyector: Inyector by lazy { Inyector(this) }

    override fun onCreate() {
        super.onCreate()
        NotificacionesPedido.crearCanal(this)
    }
}
