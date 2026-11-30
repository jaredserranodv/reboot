package com.buap.reboot.dominio.repositorio

interface RepositorioBusquedasRecientes {
    fun obtener(): List<String>
    fun registrar(texto: String)
}
