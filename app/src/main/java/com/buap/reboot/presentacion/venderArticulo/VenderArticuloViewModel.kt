package com.buap.reboot.presentacion.venderArticulo

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buap.reboot.dominio.casosUso.ObtenerSesionActualCasoUso
import com.buap.reboot.dominio.casosUso.PublicarArticuloCasoUso
import com.buap.reboot.dominio.modelo.EstadoArticulo
import com.buap.reboot.nucleo.Resultado
import java.time.LocalDate

const val MAXIMO_FOTOS = 8

class VenderArticuloViewModel(
    private val publicarArticuloCasoUso: PublicarArticuloCasoUso,
    private val obtenerSesionActualCasoUso: ObtenerSesionActualCasoUso
) : ViewModel() {

    private val _estado = MutableLiveData(EstadoVenderArticulo())
    val estado: LiveData<EstadoVenderArticulo> = _estado

    private val _fotosSeleccionadas = MutableLiveData<List<Uri?>>(List(MAXIMO_FOTOS) { null })
    val fotosSeleccionadas: LiveData<List<Uri?>> = _fotosSeleccionadas

    private val _slotActivo = MutableLiveData<Int?>(null)
    val slotActivo: LiveData<Int?> = _slotActivo

    fun seleccionarSlot(indice: Int) {
        _slotActivo.value = indice
    }

    fun establecerFoto(indice: Int, uri: Uri) {
        _fotosSeleccionadas.value = _fotosSeleccionadas.value.orEmpty().toMutableList().apply { this[indice] = uri }
    }

    fun quitarFoto(indice: Int) {
        _fotosSeleccionadas.value = _fotosSeleccionadas.value.orEmpty().toMutableList().apply { this[indice] = null }
    }

    fun publicar(
        titulo: String,
        descripcion: String,
        categoria: String,
        precioTexto: String,
        estadoArticulo: EstadoArticulo,
        ciudad: String,
        rutasImagenes: List<String>,
        cantidadTexto: String
    ) {
        val idVendedor = obtenerSesionActualCasoUso.ejecutar()?.id
        if (idVendedor == null) {
            _estado.value = EstadoVenderArticulo(error = "No hay sesion activa")
            return
        }

        val precio = precioTexto.toDoubleOrNull()
        if (precio == null) {
            _estado.value = EstadoVenderArticulo(error = "El precio no es valido")
            return
        }

        val cantidadDisponible = cantidadTexto.toIntOrNull()
        if (cantidadDisponible == null || cantidadDisponible < 1) {
            _estado.value = EstadoVenderArticulo(error = "La cantidad disponible debe ser un entero positivo")
            return
        }

        _estado.value = EstadoVenderArticulo(cargando = true)
        val resultado = publicarArticuloCasoUso.ejecutar(
            idVendedor = idVendedor,
            titulo = titulo,
            descripcion = descripcion,
            categoria = categoria,
            precio = precio,
            estadoArticulo = estadoArticulo,
            ciudad = ciudad,
            fechaPublicacion = LocalDate.now().toString(),
            rutasImagenes = rutasImagenes,
            cantidadDisponible = cantidadDisponible
        )
        _estado.value = when (resultado) {
            is Resultado.Exito -> EstadoVenderArticulo(publicadoExitosamente = true)
            is Resultado.Error -> EstadoVenderArticulo(error = resultado.mensaje)
        }
    }
}
