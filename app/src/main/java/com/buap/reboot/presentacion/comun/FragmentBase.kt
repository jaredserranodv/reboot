package com.buap.reboot.presentacion.comun

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.WindowCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.viewbinding.ViewBinding
import com.buap.reboot.AplicacionReboot
import com.buap.reboot.Inyector

/** Evita repetir el manejo de ciclo de vida del binding en cada Fragment de la app. */
abstract class FragmentBase<B : ViewBinding>(
    private val enlazar: (LayoutInflater, ViewGroup?, Boolean) -> B
) : Fragment() {

    private var _binding: B? = null
    protected val binding: B get() = _binding!!

    protected val inyector: Inyector get() = (requireActivity().application as AplicacionReboot).inyector

    // Cada pestana tiene su propio NavHostFragment que nunca se destruye (solo se oculta al
    // cambiar de pestana), asi que onViewCreated no vuelve a dispararse al regresar a una
    // pantalla ya creada. Sin esto, los iconos de la barra de estado quedarian con el valor que
    // dejo la ultima pantalla visible (p. ej. una con toolbar oscuro) en vez de los propios.
    private var iconosBarraEstadoOscuros = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = enlazar(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val toolbar = view.findViewById<com.google.android.material.appbar.MaterialToolbar?>(com.buap.reboot.R.id.toolbar)
        iconosBarraEstadoOscuros = toolbar == null

        aplicarInsetsEdgeToEdge(
            ventana = requireActivity().window,
            vistaRaiz = view,
            toolbar = toolbar,
            iconosBarraEstadoOscuros = iconosBarraEstadoOscuros
        )

        if (toolbar?.navigationIcon != null) {
            toolbar.setNavigationOnClickListener {
                findNavController().navigateUp()
            }
        }
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) restaurarIconosBarraEstado()
    }

    override fun onResume() {
        super.onResume()
        restaurarIconosBarraEstado()
    }

    private fun restaurarIconosBarraEstado() {
        if (_binding == null) return
        WindowCompat.getInsetsController(requireActivity().window, requireActivity().window.decorView)
            .isAppearanceLightStatusBars = iconosBarraEstadoOscuros
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
