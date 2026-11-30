package com.buap.reboot.dominio.modelo

/** Tambien funciona como el estado de seguimiento de entrega del pedido (simulado, sin logistica real). */
enum class EstadoTransaccion(val etiqueta: String) {
    PENDIENTE("pendiente"),
    CONFIRMADA("confirmada"),
    PREPARANDO("preparando"),
    EN_CAMINO("en_camino"),
    ENTREGADA("entregada");

    /** null cuando ya no hay siguiente paso (ENTREGADA es el estado final). */
    fun siguiente(): EstadoTransaccion? = when (this) {
        PENDIENTE -> CONFIRMADA
        CONFIRMADA -> PREPARANDO
        PREPARANDO -> EN_CAMINO
        EN_CAMINO -> ENTREGADA
        ENTREGADA -> null
    }

    companion object {
        fun desdeEtiqueta(etiqueta: String): EstadoTransaccion =
            entries.firstOrNull { it.etiqueta == etiqueta } ?: PENDIENTE
    }
}
