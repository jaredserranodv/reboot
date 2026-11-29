package com.buap.reboot.presentacion.comun

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText

enum class MarcaTarjeta { VISA, MASTERCARD, AMEX, DESCONOCIDA }

fun soloDigitos(texto: String): String = texto.filter { it.isDigit() }

fun formatearNumeroTarjeta(digitos: String): String =
    soloDigitos(digitos).take(16).chunked(4).joinToString(" ")

fun formatearTelefono(digitos: String): String {
    val d = soloDigitos(digitos).take(10)
    return listOfNotNull(
        d.take(3).takeIf { it.isNotEmpty() },
        d.drop(3).take(3).takeIf { it.isNotEmpty() },
        d.drop(6).take(4).takeIf { it.isNotEmpty() }
    ).joinToString(" ")
}

fun formatearFechaVencimiento(digitos: String): String {
    val d = soloDigitos(digitos).take(4)
    return if (d.length <= 2) d else "${d.take(2)}/${d.drop(2)}"
}

/** Deteccion por rango BIN/IIN de los primeros digitos. mesVencimiento/anioVencimiento (01-12) se siguen validando aparte en Validadores al confirmar. */
fun detectarMarcaTarjeta(numero: String): MarcaTarjeta {
    val d = soloDigitos(numero)
    return when {
        d.startsWith("4") -> MarcaTarjeta.VISA
        d.startsWith("34") || d.startsWith("37") -> MarcaTarjeta.AMEX
        d.length >= 2 && d.take(2).toInt() in 51..55 -> MarcaTarjeta.MASTERCARD
        d.length >= 4 && d.take(4).toInt() in 2221..2720 -> MarcaTarjeta.MASTERCARD
        else -> MarcaTarjeta.DESCONOCIDA
    }
}

fun EditText.textoSoloDigitos(): String = soloDigitos(text?.toString().orEmpty())

// ponytail: el cursor salta al final tras reformatear; aceptable para escritura secuencial normal,
// mejorar si se reporta friccion al editar un numero en medio del campo.
private class MascaraTextWatcher(private val formatear: (String) -> String) : TextWatcher {
    private var autoformateando = false

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

    override fun afterTextChanged(s: Editable?) {
        if (autoformateando || s == null) return
        autoformateando = true
        val textoFormateado = formatear(s.toString())
        if (textoFormateado != s.toString()) {
            s.replace(0, s.length, textoFormateado)
        }
        autoformateando = false
    }
}

/**
 * Borrar el "/" (tecleado o por backspace justo despues de el) tambien borra el digito de MM
 * anterior, para que nunca quede un "/" huerfano. ponytail: si el usuario reposiciona el cursor
 * a mano y borra ahi, se quita el ultimo digito del total en vez de uno especifico de MM/AA;
 * cubre el caso real (escritura secuencial + backspace) pero no ese reacomodo manual.
 */
private class MascaraFechaVencimientoTextWatcher : TextWatcher {
    private var autoformateando = false
    private var borrandoSlash = false

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        if (autoformateando || s == null) return
        borrandoSlash = count == 1 && after == 0 && start < s.length && s[start] == '/'
    }

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

    override fun afterTextChanged(s: Editable?) {
        if (autoformateando || s == null) return
        autoformateando = true
        var digitos = soloDigitos(s.toString())
        if (borrandoSlash && digitos.isNotEmpty()) {
            digitos = digitos.dropLast(1)
        }
        val textoFormateado = formatearFechaVencimiento(digitos)
        if (textoFormateado != s.toString()) {
            s.replace(0, s.length, textoFormateado)
        }
        autoformateando = false
    }
}

/** inputType="number" instala un KeyListener que tambien actua como InputFilter y descarta
 * cualquier caracter no numerico insertado por el propio watcher (ej. el espacio del agrupado).
 * Se limpia aqui porque el propio formateador ya acota longitud/caracteres validos. */
private fun EditText.limpiarFiltroDeTeclado() {
    filters = emptyArray()
}

fun EditText.aplicarMascaraTarjeta() {
    limpiarFiltroDeTeclado()
    addTextChangedListener(MascaraTextWatcher(::formatearNumeroTarjeta))
}

fun EditText.aplicarMascaraTelefono() {
    limpiarFiltroDeTeclado()
    addTextChangedListener(MascaraTextWatcher(::formatearTelefono))
}

fun EditText.aplicarMascaraFechaVencimiento() {
    limpiarFiltroDeTeclado()
    addTextChangedListener(MascaraFechaVencimientoTextWatcher())
}
