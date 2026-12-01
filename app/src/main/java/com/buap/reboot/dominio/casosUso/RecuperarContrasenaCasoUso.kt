package com.buap.reboot.dominio.casosUso

import com.buap.reboot.dominio.repositorio.RepositorioUsuarios
import com.buap.reboot.nucleo.Resultado
import com.buap.reboot.nucleo.Validadores
import org.mindrot.jbcrypt.BCrypt

/**
 * Recuperacion de contrasena mediante pregunta de seguridad (no hay backend ni correo real).
 */
class RecuperarContrasenaCasoUso(
    private val repositorioUsuarios: RepositorioUsuarios
) {
    fun obtenerPreguntaSeguridad(correo: String): Resultado<String> {
        val usuario = repositorioUsuarios.buscarPorCorreo(correo)
            ?: return Resultado.Error("No existe una cuenta con ese correo")
        return Resultado.Exito(usuario.preguntaSeguridad)
    }

    fun validarRespuestaSeguridad(correo: String, respuestaSeguridad: String): Resultado<Unit> {
        val usuario = repositorioUsuarios.buscarPorCorreo(correo)
            ?: return Resultado.Error("No existe una cuenta con ese correo")
        if (!usuario.respuestaSeguridad.equals(respuestaSeguridad.trim(), ignoreCase = true)) {
            return Resultado.Error("La respuesta de seguridad es incorrecta")
        }
        return Resultado.Exito(Unit)
    }

    fun restablecerContrasena(correo: String, nuevaContrasena: String, confirmacion: String): Resultado<Unit> {
        if (!Validadores.esContrasenaValida(nuevaContrasena)) {
            return Resultado.Error("La contrasena no cumple los requisitos minimos")
        }
        if (!Validadores.contrasenasCoinciden(nuevaContrasena, confirmacion)) {
            return Resultado.Error("Las contrasenas no coinciden")
        }
        val usuario = repositorioUsuarios.buscarPorCorreo(correo)
            ?: return Resultado.Error("No existe una cuenta con ese correo")

        repositorioUsuarios.actualizarContrasena(usuario.id, BCrypt.hashpw(nuevaContrasena, BCrypt.gensalt()))
        return Resultado.Exito(Unit)
    }
}
