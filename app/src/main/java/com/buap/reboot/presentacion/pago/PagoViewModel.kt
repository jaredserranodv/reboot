package com.buap.reboot.presentacion.pago

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buap.reboot.dominio.casosUso.AgregarMetodoPagoCasoUso
import com.buap.reboot.dominio.casosUso.GuardarDireccionCasoUso
import com.buap.reboot.dominio.casosUso.ObtenerCarritoCasoUso
import com.buap.reboot.dominio.casosUso.ObtenerDetalleArticuloCasoUso
import com.buap.reboot.dominio.casosUso.ObtenerDireccionesCasoUso
import com.buap.reboot.dominio.casosUso.ObtenerMetodosPagoCasoUso
import com.buap.reboot.dominio.casosUso.ObtenerSesionActualCasoUso
import com.buap.reboot.dominio.casosUso.QuitarDelCarritoCasoUso
import com.buap.reboot.dominio.casosUso.RealizarCompraCasoUso
import com.buap.reboot.dominio.modelo.DatosPago
import com.buap.reboot.dominio.modelo.DireccionEnvio
import com.buap.reboot.dominio.modelo.direccionCompleta
import com.buap.reboot.nucleo.Resultado
import java.time.LocalDate

private const val PREFIJO_SIGLO = 2000
private const val ETIQUETA_DIRECCION_COMPRA = "Direccion de compra"

class PagoViewModel(
    private val obtenerDetalleArticuloCasoUso: ObtenerDetalleArticuloCasoUso,
    private val obtenerSesionActualCasoUso: ObtenerSesionActualCasoUso,
    private val obtenerDireccionesCasoUso: ObtenerDireccionesCasoUso,
    private val guardarDireccionCasoUso: GuardarDireccionCasoUso,
    private val realizarCompraCasoUso: RealizarCompraCasoUso,
    private val obtenerCarritoCasoUso: ObtenerCarritoCasoUso,
    private val quitarDelCarritoCasoUso: QuitarDelCarritoCasoUso,
    private val obtenerMetodosPagoCasoUso: ObtenerMetodosPagoCasoUso,
    private val agregarMetodoPagoCasoUso: AgregarMetodoPagoCasoUso
) : ViewModel() {

    private val _estado = MutableLiveData(EstadoPago())
    val estado: LiveData<EstadoPago> = _estado

    fun cargarArticulo(
        idArticulo: Long,
        desdeCarrito: Boolean = false,
        idsSeleccionados: LongArray? = null,
        cantidadesSeleccionadas: IntArray? = null
    ) {
        val idUsuario = obtenerSesionActualCasoUso.ejecutar()?.id
        val metodosGuardados = idUsuario?.let { (obtenerMetodosPagoCasoUso.ejecutar(it) as? Resultado.Exito)?.datos }.orEmpty()
        val metodoSeleccionadoId = metodosGuardados.firstOrNull { it.esPredeterminado }?.id ?: metodosGuardados.firstOrNull()?.id
        val direccionesGuardadas = idUsuario?.let { (obtenerDireccionesCasoUso.ejecutar(it) as? Resultado.Exito)?.datos }.orEmpty()
        val idDireccionSeleccionada = direccionesGuardadas.firstOrNull { it.esPredeterminada }?.id ?: direccionesGuardadas.firstOrNull()?.id

        if (desdeCarrito) {
            val articulosCarritoTodos = idUsuario?.let { obtenerCarritoCasoUso.ejecutar(it) }.orEmpty()
            val articulosCarrito = if (idsSeleccionados != null) {
                val idsSet = idsSeleccionados.toSet()
                articulosCarritoTodos.filter { it.id in idsSet }
            } else {
                articulosCarritoTodos
            }
            val cantidadesCarrito = if (idsSeleccionados != null && cantidadesSeleccionadas != null) {
                idsSeleccionados.zip(cantidadesSeleccionadas.toList()).toMap()
            } else {
                emptyMap()
            }
            _estado.value = EstadoPago(
                esCarrito = true,
                articulosCarrito = articulosCarrito,
                cantidadesCarrito = cantidadesCarrito,
                metodosGuardados = metodosGuardados,
                metodoSeleccionadoId = metodoSeleccionadoId,
                direccionesGuardadas = direccionesGuardadas,
                idDireccionSeleccionada = idDireccionSeleccionada
            )
            return
        }

        when (val resultado = obtenerDetalleArticuloCasoUso.ejecutar(idArticulo)) {
            is Resultado.Exito -> _estado.value = EstadoPago(
                articulo = resultado.datos.articulo,
                metodosGuardados = metodosGuardados,
                metodoSeleccionadoId = metodoSeleccionadoId,
                direccionesGuardadas = direccionesGuardadas,
                idDireccionSeleccionada = idDireccionSeleccionada
            )
            is Resultado.Error -> _estado.value = EstadoPago(error = resultado.mensaje)
        }
    }

    fun seleccionarMetodo(idMetodoPago: Long?) {
        _estado.value = (_estado.value ?: EstadoPago()).copy(metodoSeleccionadoId = idMetodoPago)
    }

    fun seleccionarDireccion(idDireccion: Long?) {
        _estado.value = (_estado.value ?: EstadoPago()).copy(idDireccionSeleccionada = idDireccion)
    }

    fun confirmarPago(
        idArticulo: Long,
        numeroTarjeta: String,
        fechaVencimiento: String,
        cvv: String,
        guardarTarjeta: Boolean,
        calleYNumero: String,
        colonia: String,
        ciudad: String,
        codigoPostal: String,
        telefonoContacto: String,
        guardarDireccion: Boolean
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

        val direccionGuardadaSeleccionada = estadoActual.idDireccionSeleccionada
            ?.let { id -> estadoActual.direccionesGuardadas.firstOrNull { it.id == id } }
        val direccionNueva = if (direccionGuardadaSeleccionada == null) {
            DireccionEnvio(
                id = 0,
                idUsuario = idComprador,
                etiqueta = ETIQUETA_DIRECCION_COMPRA,
                calleYNumero = calleYNumero,
                colonia = colonia,
                ciudad = ciudad,
                codigoPostal = codigoPostal,
                telefonoContacto = telefonoContacto,
                esPredeterminada = false
            )
        } else {
            null
        }
        val direccionEnvio = direccionGuardadaSeleccionada?.direccionCompleta() ?: direccionNueva!!.direccionCompleta()

        _estado.value = estadoActual.copy(cargando = true, error = null)
        val fecha = LocalDate.now().toString()

        if (estadoActual.esCarrito) {
            val idsTransacciones = mutableListOf<Long>()
            for (articuloCarrito in estadoActual.articulosCarrito) {
                val cantidad = estadoActual.cantidadesCarrito[articuloCarrito.id] ?: 1
                val resultado = realizarCompraCasoUso.ejecutar(articuloCarrito.id, idComprador, datosPago, direccionEnvio, fecha, cantidad)
                if (resultado is Resultado.Error) {
                    _estado.value = estadoActual.copy(cargando = false, error = resultado.mensaje)
                    return
                }
                idsTransacciones.add((resultado as Resultado.Exito).datos.id)
            }
            // Solo se quitan del carrito los articulos que realmente se pagaron en esta compra;
            // los que el usuario dejo sin marcar deben seguir ahi para una compra futura.
            estadoActual.articulosCarrito.forEach { quitarDelCarritoCasoUso.ejecutar(idComprador, it.id) }
            guardarTarjetaSiAplica(datosPago, guardarTarjeta, idComprador)
            guardarDireccionSiAplica(direccionNueva, guardarDireccion)
            _estado.value = estadoActual.copy(
                cargando = false,
                pagoConfirmado = true,
                idTransaccionConfirmada = idsTransacciones.lastOrNull() ?: 0L,
                idsTransaccionesConfirmadas = idsTransacciones
            )
            return
        }

        val resultado = realizarCompraCasoUso.ejecutar(idArticulo, idComprador, datosPago, direccionEnvio, fecha)
        _estado.value = when (resultado) {
            is Resultado.Exito -> {
                guardarTarjetaSiAplica(datosPago, guardarTarjeta, idComprador)
                guardarDireccionSiAplica(direccionNueva, guardarDireccion)
                estadoActual.copy(
                    cargando = false,
                    pagoConfirmado = true,
                    idTransaccionConfirmada = resultado.datos.id,
                    idsTransaccionesConfirmadas = listOf(resultado.datos.id)
                )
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

    private fun guardarDireccionSiAplica(direccionNueva: DireccionEnvio?, guardarDireccion: Boolean) {
        if (!guardarDireccion || direccionNueva == null) return
        guardarDireccionCasoUso.ejecutar(direccionNueva)
    }
}
