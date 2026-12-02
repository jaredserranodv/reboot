package com.buap.reboot.presentacion.busqueda

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import com.buap.reboot.R
import com.buap.reboot.databinding.FragmentBuscarBinding
import com.buap.reboot.presentacion.comun.FabricaViewModel
import com.buap.reboot.presentacion.comun.FragmentBase

private const val COLUMNAS_CATEGORIAS = 2

class BuscarFragment : FragmentBase<FragmentBuscarBinding>(FragmentBuscarBinding::inflate) {

    private val viewModel: BuscarViewModel by viewModels {
        FabricaViewModel { BuscarViewModel(inyector.obtenerBusquedasRecientesCasoUso, inyector.registrarBusquedaRecienteCasoUso) }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.campoBusqueda.setOnEditorActionListener { campo, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_SEARCH) {
                buscar(campo.text.toString())
                true
            } else {
                false
            }
        }

        binding.listaCategorias.layoutManager = GridLayoutManager(requireContext(), COLUMNAS_CATEGORIAS)
        binding.listaCategorias.adapter = CategoriaAdapter(
            categorias = resources.getStringArray(R.array.categorias_populares).toList(),
            alHacerClic = { categoria -> irAResultadosPorCategoria(categoria) }
        )

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.grupoRecientes.removeAllViews()
            estado.busquedasRecientes.forEach { texto ->
                binding.grupoRecientes.addView(crearChip(texto) { buscar(texto) })
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargar()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) viewModel.cargar()
    }

    private fun irAResultadosPorCategoria(categoria: String) {
        viewModel.registrarBusqueda(categoria)
        navegarAResultados(Bundle().apply { putString("categoria", categoria.trim()) })
    }

    private fun buscar(texto: String) {
        if (texto.isBlank()) return
        viewModel.registrarBusqueda(texto)
        navegarAResultados(Bundle().apply { putString("texto", texto) })
    }

    /**
     * Se navega por id de destino (no por accion) porque esta pantalla tambien puede
     * dispararse estando ya parado en resultadosBusquedaFragment (re-busqueda), y esa
     * accion solo existe como salida de buscarFragment. El popUpTo inclusive reemplaza
     * la instancia actual de resultados en vez de apilar una nueva.
     */
    private fun navegarAResultados(argumentos: Bundle) {
        findNavController().navigate(
            R.id.resultadosBusquedaFragment,
            argumentos,
            navOptions { popUpTo(R.id.resultadosBusquedaFragment) { inclusive = true } }
        )
    }

    private fun crearChip(texto: String, alHacerClic: () -> Unit): Chip =
        Chip(requireContext()).apply {
            text = texto
            isClickable = true
            setOnClickListener { alHacerClic() }
        }
}
