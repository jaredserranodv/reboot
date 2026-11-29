package com.buap.reboot.presentacion.pago

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buap.reboot.dominio.casosUso.AgregarMetodoPagoCasoUso
import com.buap.reboot.dominio.casosUso.ObtenerCarritoCasoUso
import com.buap.reboot.dominio.casosUso.ObtenerDetalleArticuloCasoUso
import com.buap.reboot.dominio.casosUso.ObtenerDireccionPredeterminadaCasoUso
import com.buap.reboot.dominio.casosUso.ObtenerMetodosPagoCasoUso
import com.buap.reboot.dominio.casosUso.ObtenerSesionActualCasoUso
import com.buap.reboot.dominio.casosUso.RealizarCompraCasoUso
import com.buap.reboot.dominio.casosUso.VaciarCarritoCasoUso
import com.buap.reboot.dominio.modelo.DatosPago
import com.buap.reboot.dominio.modelo.direccionCompleta
import com.buap.reboot.nucleo.Resultado
import java.time.LocalDate

private const val PREFIJO_SIGLO = 2000

class PagoViewModel(
    private val obtenerDetalleArticuloCasoUso: ObtenerDetalleArticuloCasoUso,
    private val obtenerSesionActualCasoUso: ObtenerSesionActualCasoUso,
    private val obtenerDireccionPredeterminadaCasoUso: ObtenerDireccionPredeterminadaCasoUso,
    private val realizarCompraCasoUso: RealizarCompraCasoUso,
    private val obtenerCarritoCasoUso: ObtenerCarritoCasoUso,
    private val vaciarCarritoCasoUso: VaciarCarritoCasoUso,
    private val obtenerMetodosPagoCasoUso: ObtenerMetodosPagoCasoUso,
    private val agregarMetodoPagoCasoUso: AgregarMetodoPagoCasoUso
) : ViewModel() {

    private val _estado = MutableLiveData(EstadoPago())
    val estado: LiveData<EstadoPago> = _estado

    fun cargarArticulo(idArticulo: Long, desdeCarrito: Boolean = false) {
        val idUsuario = obtenerSesionActualCasoUso.ejecutar()?.id
        val direccionPredeterminada = idUsuario?.let { obtenerDireccionPredeterminadaCasoUso.ejecutar(it)?.direccionCompleta() }
        val metodosGuardados = idUsuario?.let { (obtenerMetodosPagoCasoUso.ejecutar(it) as? Resultado.Exito)?.datos }.orEmpty()
        val metodoSeleccionadoId = metodosGuardados.firstOrNull { it.esPredeterminado }?.id ?: metodosGuardados.firstOrNull()?.id

        if (desdeCarrito) {
            val articulosCarrito = idUsuario?.let { obtenerCarritoCasoUso.ejecutar(it) }.orEmpty()
            _estado.value = EstadoPago(
                esCarrito = true,
                articulosCarrito = articulosCarrito,
                direccionPredeterminada = direccionPredeterminada,
                metodosGuardados = metodosGuardados,
                metodoSeleccionadoId = metodoSeleccionadoId
            )
            return
        }

        when (val resultado = obtenerDetalleArticuloCasoUso.ejecutar(idArticulo)) {
            is Resultado.Exito -> _estado.value = EstadoPago(
                articulo = resultado.datos.articulo,
                direccionPredeterminada = direccionPredeterminada,
                metodosGuardados = metodosGuardados,
                metodoSeleccionadoId = metodoSeleccionadoId
            )
            is Resultado.Error -> _estado.value = EstadoPago(error = resultado.mensaje)
        }
    }

    fun seleccionarMetodo(idMetodoPago: Long?) {
        _estado.value = (_estado.value ?: EstadoPago()).copy(metodoSeleccionadoId = idMetodoPago)
    }

    fun confirmarPago(
        idArticulo: Long,
        numeroTarjeta: String,
        fechaVencimiento: String,
        cvv: String,
        direccionEnvio: String,
        guardarTarjeta: Boolean
    ) {
        val estadoActual = _estado.value ?: EstadoPago()
        val idComprador = obtenerSesionActualCasoUso.ejecutar()?.id
        if (idComprador == null) {
            _estado.value = estadoActual.copy(error = "No hay sesion activa")
            return
        }

        val datosPago = estadoActual.metodoSeleccionadoId
            ?.let { DatosPago.TarjetaGuardada(it, cvv) }
            ?: DatosPago.TarjetaNueva(numeroTarjeta, fechaVencimiento, cvv)

        _estado.value = estadoActual.copy(cargando = true, error = null)
        val fecha = LocalDate.now().toString()

        if (estadoActual.esCarrito) {
            var idTransaccion = 0L
            for (articuloCarrito in estadoActual.articulosCarrito) {
                val resultado = realizarCompraCasoUso.ejecutar(articuloCarrito.id, idComprador, datosPago, direccionEnvio, fecha)
                if (resultado is Resultado.Error) {
                    _estado.value = estadoActual.copy(cargando = false, error = resultado.mensaje)
                    return
                }
                idTransaccion = (resultado as Resultado.Exito).datos.id
            }
            vaciarCarritoCasoUso.ejecutar(idComprador)
            guardarTarjetaSiAplica(datosPago, guardarTarjeta, idComprador)
            _estado.value = estadoActual.copy(cargando = false, pagoConfirmado = true, idTransaccionConfirmada = idTransaccion)
            return
        }

        val resultado = realizarCompraCasoUso.ejecutar(idArticulo, idComprador, datosPago, direccionEnvio, fecha)
        _estado.value = when (resultado) {
            is Resultado.Exito -> {
                guardarTarjetaSiAplica(datosPago, guardarTarjeta, idComprador)
                estadoActual.copy(cargando = false, pagoConfirmado = true, idTransaccionConfirmada = resultado.datos.id)
            }
            is Resultado.Error -> estadoActual.copy(cargando = false, error = resultado.mensaje)
        }
    }

    private fun guardarTarjetaSiAplica(datosPago: DatosPago, guardarTarjeta: Boolean, idUsuario: Long) {
        if (!guardarTarjeta || datosPago !is DatosPago.TarjetaNueva) return
        val (mes, anioCorto) = datosPago.fechaVencimiento.split("/")
        agregarMetodoPagoCasoUso.ejecutar(
            idUsuario = idUsuario,
            numeroTarjeta = datosPago.numeroTarjeta,
            mesVencimiento = mes.toInt(),
            anioVencimiento = PREFIJO_SIGLO + anioCorto.toInt(),
            esPredeterminado = false
        )
    }
}
