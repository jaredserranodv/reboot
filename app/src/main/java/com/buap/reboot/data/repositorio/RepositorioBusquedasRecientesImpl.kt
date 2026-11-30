package com.buap.reboot.data.repositorio

import android.content.Context
import com.buap.reboot.dominio.repositorio.RepositorioBusquedasRecientes

private const val PREFS_BUSQUEDAS = "reboot_busquedas_recientes"
private const val CLAVE_RECIENTES = "recientes"
private const val SEPARADOR = "|||"
private const val MAXIMO_RECIENTES = 8

/** No es informacion sensible (solo texto de busqueda), por eso SharedPreferences normal y no cifrado. */
class RepositorioBusquedasRecientesImpl(contexto: Context) : RepositorioBusquedasRecientes {

    private val preferencias = contexto.getSharedPreferences(PREFS_BUSQUEDAS, Context.MODE_PRIVATE)

    override fun obtener(): List<String> =
        preferencias.getString(CLAVE_RECIENTES, null)
            ?.split(SEPARADOR)
            ?.filter { it.isNotBlank() }
            ?: emptyList()

    override fun registrar(texto: String) {
        if (texto.isBlank()) return
        val actuales = obtener()
        val actualizadas = (listOf(texto.trim()) + actuales.filterNot { it.equals(texto.trim(), ignoreCase = true) })
            .take(MAXIMO_RECIENTES)
        preferencias.edit().putString(CLAVE_RECIENTES, actualizadas.joinToString(SEPARADOR)).apply()
    }
}
