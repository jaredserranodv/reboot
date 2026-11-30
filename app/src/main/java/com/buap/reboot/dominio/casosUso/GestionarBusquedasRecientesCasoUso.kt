package com.buap.reboot.dominio.casosUso

import com.buap.reboot.dominio.repositorio.RepositorioBusquedasRecientes

class ObtenerBusquedasRecientesCasoUso(
    private val repositorioBusquedasRecientes: RepositorioBusquedasRecientes
) {
    fun ejecutar(): List<String> = repositorioBusquedasRecientes.obtener()
}

class RegistrarBusquedaRecienteCasoUso(
    private val repositorioBusquedasRecientes: RepositorioBusquedasRecientes
) {
    fun ejecutar(texto: String) = repositorioBusquedasRecientes.registrar(texto)
}
