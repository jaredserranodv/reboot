package com.buap.reboot.presentacion.inicio

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.viewModels
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import com.buap.reboot.R
import com.buap.reboot.databinding.FragmentInicioBinding
import com.buap.reboot.dominio.modelo.Articulo
import com.buap.reboot.presentacion.comun.ArticuloAdapter
import com.buap.reboot.presentacion.comun.FabricaViewModel
import com.buap.reboot.presentacion.comun.FragmentBase

private const val COLUMNAS_GRID = 2

class InicioFragment : FragmentBase<FragmentInicioBinding>(FragmentInicioBinding::inflate) {

    private val viewModel: InicioViewModel by viewModels {
        FabricaViewModel { InicioViewModel(inyector.obtenerArticulosPublicadosCasoUso) }
    }

    private val adapter = ArticuloAdapter { articulo -> irADetalle(articulo) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.listaArticulos.layoutManager = GridLayoutManager(requireContext(), COLUMNAS_GRID)
        binding.listaArticulos.adapter = adapter

        binding.botonPublicar.setOnClickListener {
            findNavController().navigate(R.id.accion_inicio_a_vender)
        }

        binding.campoBusqueda.setOnEditorActionListener { campo, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_SEARCH) {
                buscarDesdeInicio(campo.text?.toString().orEmpty())
                true
            } else {
                false
            }
        }
        binding.contenedorBusqueda.setEndIconOnClickListener {
            buscarDesdeInicio(binding.campoBusqueda.text?.toString().orEmpty())
        }

        resources.getStringArray(R.array.categorias_populares).forEach { categoria ->
            binding.grupoCategorias.addView(crearChipCategoria(categoria))
        }

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.indicadorCarga.visibility = if (estado.cargando) View.VISIBLE else View.GONE
            adapter.submitList(estado.articulos)
            binding.textoVacio.visibility = if (!estado.cargando && estado.articulos.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.cargar()
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargar()
    }

    private fun irADetalle(articulo: Articulo) {
        findNavController().navigate(
            R.id.accion_inicio_a_detalle,
            Bundle().apply { putLong("idArticulo", articulo.id) }
        )
    }

    private fun buscarDesdeInicio(texto: String) {
        if (texto.isBlank()) return
        inyector.registrarBusquedaRecienteCasoUso.ejecutar(texto)
        irAResultadosEnPestanaBuscar(Bundle().apply { putString("texto", texto) })
    }

    private fun crearChipCategoria(categoria: String): Chip =
        Chip(requireContext()).apply {
            text = categoria
            isClickable = true
            setOnClickListener {
                irAResultadosEnPestanaBuscar(Bundle().apply { putString("categoria", categoria) })
            }
        }

    /**
     * La barra de busqueda y los chips de categoria son visibles sin importar en que destino
     * este el controller de la pestana Buscar, asi que cada busqueda debe reemplazar cualquier
     * resultadosBusquedaFragment previo (popUpTo) en vez de apilarse arriba del anterior.
     */
    private fun irAResultadosEnPestanaBuscar(argumentos: Bundle) {
        (activity as? com.buap.reboot.MainActivity)?.seleccionarPestana(R.id.buscarFragment) { controller: NavController ->
            controller.navigate(
                R.id.resultadosBusquedaFragment,
                argumentos,
                navOptions { popUpTo(R.id.buscarFragment) { inclusive = false } }
            )
        }
    }
}
