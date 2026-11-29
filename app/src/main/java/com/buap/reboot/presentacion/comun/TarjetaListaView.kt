package com.buap.reboot.presentacion.comun

import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.buap.reboot.R
import com.buap.reboot.databinding.ViewTarjetaListaBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

/** Tarjeta reutilizable para listas (imagen + titulo + subtitulo + texto/chip trailing + acciones opcionales). */
class TarjetaListaView(context: Context, attrs: AttributeSet?) : MaterialCardView(context, attrs) {

    private val binding = ViewTarjetaListaBinding.inflate(LayoutInflater.from(context), this, true)

    var titulo: CharSequence
        get() = binding.titulo.text
        set(value) {
            binding.titulo.text = value
        }

    var subtitulo: CharSequence?
        get() = binding.subtitulo.text
        set(value) {
            binding.subtitulo.text = value
            binding.subtitulo.visibility = if (value.isNullOrBlank()) View.GONE else View.VISIBLE
        }

    fun cargarImagenArticulo(rutaImagen: String?) {
        binding.imagen.setImageDrawable(null)
        binding.imagen.cargarFotoArticulo(rutaImagen)
    }

    fun setImagenRecurso(@DrawableRes idRecurso: Int) {
        binding.imagen.scaleType = ImageView.ScaleType.CENTER_CROP
        binding.imagen.background = ContextCompat.getDrawable(context, R.color.reboot_tarjeta)
        binding.imagen.setPadding(0, 0, 0, 0)
        binding.imagen.imageTintList = null
        binding.imagen.setImageResource(idRecurso)
    }

    /** Icono pequeno (circulo ~36dp dentro del slot de 64dp) con fondo de color solido y el propio icono en blanco. */
    fun setImagenIconoConFondo(@DrawableRes icono: Int, @ColorInt colorFondo: Int) {
        val inset = (14 * resources.displayMetrics.density).toInt()
        binding.imagen.scaleType = ImageView.ScaleType.CENTER_INSIDE
        binding.imagen.setPadding(inset, inset, inset, inset)
        binding.imagen.background = ContextCompat.getDrawable(context, R.drawable.fondo_badge_circular)?.apply {
            setTint(colorFondo)
        }
        binding.imagen.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.white))
        binding.imagen.setImageResource(icono)
    }

    /** esChip=true aplica el mismo estilo de badge (fondo + padding) usado hoy para estados como "Activo"/"Vendido". */
    fun setTextoTrailing(texto: CharSequence?, esChip: Boolean = false) {
        binding.textoTrailing.text = texto
        binding.textoTrailing.visibility = if (texto.isNullOrBlank()) View.GONE else View.VISIBLE
        if (esChip) {
            binding.textoTrailing.setBackgroundColor(ContextCompat.getColor(context, R.color.reboot_tarjeta))
            val padH = (8 * resources.displayMetrics.density).toInt()
            val padV = (2 * resources.displayMetrics.density).toInt()
            binding.textoTrailing.setPadding(padH, padV, padH, padV)
        } else {
            binding.textoTrailing.background = null
            binding.textoTrailing.setPadding(0, 0, 0, 0)
        }
    }

    fun limpiarAcciones() {
        binding.contenedorAcciones.removeAllViews()
    }

    fun agregarAccion(texto: CharSequence, alClic: () -> Unit): MaterialButton {
        val boton = LayoutInflater.from(context)
            .inflate(R.layout.item_boton_accion_tarjeta, binding.contenedorAcciones, false) as MaterialButton
        boton.text = texto
        boton.setOnClickListener { alClic() }
        binding.contenedorAcciones.addView(boton)
        return boton
    }
}
