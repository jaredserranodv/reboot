package com.buap.reboot.presentacion.comun

import android.view.View
import android.view.Window
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.appbar.MaterialToolbar

/**
 * Logica de insets compartida por pantallas edge-to-edge (Activity o Dialog): aplica el inset de la
 * barra de estado al toolbar (o a la raiz si no hay toolbar) y, opcionalmente, el inset inferior
 * (barra de gestos) a la raiz, para que su contenido no quede pegado a ningun borde del sistema.
 */
fun aplicarInsetsEdgeToEdge(
    ventana: Window,
    vistaRaiz: View,
    toolbar: MaterialToolbar?,
    iconosBarraEstadoOscuros: Boolean,
    aplicarInsetInferior: Boolean = false
) {
    WindowCompat.getInsetsController(ventana, ventana.decorView).isAppearanceLightStatusBars = iconosBarraEstadoOscuros

    val vistaParaInsetSuperior = toolbar ?: vistaRaiz
    val paddingSuperiorOriginal = vistaParaInsetSuperior.paddingTop
    val paddingInferiorOriginal = vistaRaiz.paddingBottom

    ViewCompat.setOnApplyWindowInsetsListener(vistaRaiz) { v, insets ->
        val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
        vistaParaInsetSuperior.updatePadding(top = paddingSuperiorOriginal + statusBarTop)

        if (aplicarInsetInferior) {
            val navigationBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            v.updatePadding(bottom = paddingInferiorOriginal + navigationBarBottom)
        }
        insets
    }
    ViewCompat.requestApplyInsets(vistaRaiz)
}
