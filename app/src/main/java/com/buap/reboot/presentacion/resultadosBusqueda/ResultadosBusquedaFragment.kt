package com.buap.reboot.presentacion.resultadosBusqueda

import android.os.Bundle
import android.view.View
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.buap.reboot.R
import com.buap.reboot.databinding.FragmentResultadosBusquedaBinding
import com.buap.reboot.dominio.modelo.EstadoArticulo
import com.buap.reboot.dominio.modelo.FiltrosBusqueda
import com.buap.reboot.presentacion.comun.ArticuloAdapter
import com.buap.reboot.presentacion.comun.FabricaViewModel
import com.buap.reboot.presentacion.comun.FragmentBase

private const val COLUMNAS_GRID = 2

class ResultadosBusquedaFragment :
    FragmentBase<FragmentResultadosBusquedaBinding>(FragmentResultadosBusquedaBinding::inflate) {

    private val viewModel: ResultadosBusquedaViewModel by viewModels {
        FabricaViewModel { ResultadosBusquedaViewModel(inyector.buscarArticulosCasoUso) }
    }

    private val adapter = ArticuloAdapter { articulo ->
        findNavController().navigate(
            R.id.accion_resultados_a_detalle,
            Bundle().apply { putLong("idArticulo", articulo.id) }
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.listaArticulos.layoutManager = GridLayoutManager(requireContext(), COLUMNAS_GRID)
        binding.listaArticulos.adapter = adapter

        binding.botonFiltros.setOnClickListener {
            FiltrosModalFragment.nuevaInstancia(viewModel.estado.value?.filtros ?: FiltrosBusqueda())
                .show(parentFragmentManager, "FiltrosModalFragment")
        }

        setFragmentResultListener(RESULTADO_FILTROS) { _, bundle ->
            val textoArg = arguments?.getString("texto").orEmpty()
            val categoria = bundle.getString("categoria")
            val texto = if (categoria != null && textoArg.equals(categoria, ignoreCase = true)) "" else textoArg
            viewModel.buscar(
                FiltrosBusqueda(
                    texto = texto,
                    categoria = categoria,
                    precioMinimo = bundle.get("precioMinimo") as? Double,
                    precioMaximo = bundle.get("precioMaximo") as? Double,
                    ciudad = bundle.getString("ciudad"),
                    estadoArticulo = bundle.getString("estado")?.let { EstadoArticulo.desdeEtiqueta(it) }
                )
            )
        }

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.indicadorCarga.visibility = if (estado.cargando) View.VISIBLE else View.GONE
            adapter.submitList(estado.articulos)
            binding.textoVacio.visibility = if (!estado.cargando && estado.articulos.isEmpty()) View.VISIBLE else View.GONE
            actualizarBadgeFiltros(estado.filtros)
        }

        val textoInicial = arguments?.getString("texto")?.trim().orEmpty()
        val categoriaInicial = arguments?.getString("categoria")?.trim().orEmpty()
        val textoFiltro = if (categoriaInicial.isNotEmpty() && textoInicial.equals(categoriaInicial, ignoreCase = true)) {
            ""
        } else {
            textoInicial
        }
        viewModel.buscar(FiltrosBusqueda(texto = textoFiltro, categoria = categoriaInicial.takeIf { it.isNotEmpty() }))
    }

    private fun actualizarBadgeFiltros(filtros: FiltrosBusqueda) {
        val activos = listOf(
            filtros.categoria, filtros.ciudad, filtros.estadoArticulo,
            filtros.precioMinimo, filtros.precioMaximo
        ).count { it != null }
        binding.badgeFiltros.text = activos.toString()
        binding.badgeFiltros.visibility = if (activos > 0) View.VISIBLE else View.GONE
    }
}
