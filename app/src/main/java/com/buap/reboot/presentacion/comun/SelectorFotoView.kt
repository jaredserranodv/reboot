package com.buap.reboot.presentacion.comun

import android.content.Context
import android.net.Uri
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.buap.reboot.databinding.ViewSelectorFotoBinding

/** Recuadro reutilizable para seleccionar/previsualizar una foto (usado en Vender, reutilizable en Editar articulo). */
class SelectorFotoView(context: Context, attrs: AttributeSet?) : ConstraintLayout(context, attrs) {

    private val binding = ViewSelectorFotoBinding.inflate(LayoutInflater.from(context), this, true)

    var alHacerClic: (() -> Unit)? = null
    var alQuitar: (() -> Unit)? = null

    private var tieneFoto = false

    var esPrincipal: Boolean = false
        set(value) {
            field = value
            actualizarOverlay()
        }

    init {
        binding.imagenMiniatura.setOnClickListener { alHacerClic?.invoke() }
        binding.overlayAgregar.setOnClickListener { alHacerClic?.invoke() }
        binding.botonQuitar.setOnClickListener { alQuitar?.invoke() }
    }

    fun mostrarFoto(uri: Uri) {
        tieneFoto = true
        binding.imagenMiniatura.setImageURI(uri)
        actualizarOverlay()
    }

    fun mostrarFoto(rutaImagen: String?) {
        if (rutaImagen.isNullOrBlank()) return
        tieneFoto = true
        binding.imagenMiniatura.cargarFotoArticulo(rutaImagen)
        actualizarOverlay()
    }

    fun limpiar() {
        tieneFoto = false
        binding.imagenMiniatura.setImageDrawable(null)
        actualizarOverlay()
    }

    private fun actualizarOverlay() {
        binding.overlayAgregar.visibility = if (tieneFoto) View.GONE else View.VISIBLE
        binding.botonQuitar.visibility = if (tieneFoto) View.VISIBLE else View.GONE
        binding.etiquetaPrincipal.visibility = if (esPrincipal) View.VISIBLE else View.GONE
    }
}
