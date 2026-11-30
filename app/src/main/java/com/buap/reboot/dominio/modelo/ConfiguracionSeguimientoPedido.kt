package com.buap.reboot.dominio.modelo

import java.util.concurrent.TimeUnit

/** Parametros de la simulacion de entrega. Unico lugar a tocar para pasar de demo a "produccion". */
object ConfiguracionSeguimientoPedido {
    // Demo: cada paso (CONFIRMADA->PREPARANDO->EN_CAMINO->ENTREGADA) avanza solo, sin backend real.
    // Para produccion simulada, cambiar a TimeUnit.HOURS.toMillis(1) o el intervalo real deseado.
    val INTERVALO_AVANCE_ESTADO_MS: Long = TimeUnit.SECONDS.toMillis(20)

    // Horas (desde la confirmacion) que se muestran como entrega estimada al usuario.
    const val HORAS_ENTREGA_ESTIMADA: Long = 3
}
