package com.buap.reboot.presentacion.recuperarContrasena

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.buap.reboot.dominio.casosUso.RecuperarContrasenaCasoUso
import com.buap.reboot.nucleo.Resultado

class RecuperarContrasenaViewModel(
    private val recuperarContrasenaCasoUso: RecuperarContrasenaCasoUso
) : ViewModel() {

    private val _estado = MutableLiveData(EstadoRecuperarContrasena())
    val estado: LiveData<EstadoRecuperarContrasena> = _estado

    fun solicitarPreguntaSeguridad(correo: String) {
        val actual = _estado.value ?: EstadoRecuperarContrasena()
        when (val resultado = recuperarContrasenaCasoUso.obtenerPreguntaSeguridad(correo)) {
            is Resultado.Exito -> _estado.value = EstadoRecuperarContrasena(
                paso = 2,
                correo = correo,
                preguntaSeguridad = resultado.datos
            )
            is Resultado.Error -> _estado.value = actual.copy(error = resultado.mensaje)
        }
    }

    fun validarRespuesta(respuestaSeguridad: String) {
        val actual = _estado.value ?: return
        when (val resultado = recuperarContrasenaCasoUso.validarRespuestaSeguridad(actual.correo, respuestaSeguridad)) {
            is Resultado.Exito -> _estado.value = actual.copy(paso = 3, error = null)
            is Resultado.Error -> _estado.value = actual.copy(error = resultado.mensaje)
        }
    }

    fun restablecerContrasena(nuevaContrasena: String, confirmacion: String) {
        val actual = _estado.value ?: return
        when (val resultado = recuperarContrasenaCasoUso.restablecerContrasena(actual.correo, nuevaContrasena, confirmacion)) {
            is Resultado.Exito -> _estado.value = actual.copy(restablecidoExitosamente = true, error = null)
            is Resultado.Error -> _estado.value = actual.copy(error = resultado.mensaje)
        }
    }
}
