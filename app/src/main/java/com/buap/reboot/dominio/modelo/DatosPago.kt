package com.buap.reboot.dominio.modelo

/** El numero completo solo existe aqui, de forma transitoria, durante la transaccion simulada. */
sealed class DatosPago {
    abstract val cvv: String

    data class TarjetaNueva(
        val numeroTarjeta: String,
        val fechaVencimiento: String,
        override val cvv: String
    ) : DatosPago()

    data class TarjetaGuardada(
        val idMetodoPago: Long,
        override val cvv: String
    ) : DatosPago()
}
