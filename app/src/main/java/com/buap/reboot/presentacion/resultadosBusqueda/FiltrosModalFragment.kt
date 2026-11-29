package com.buap.reboot.presentacion.resultadosBusqueda

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import com.buap.reboot.R
import com.buap.reboot.databinding.FragmentFiltrosModalBinding
import com.buap.reboot.dominio.modelo.EstadoArticulo
import com.buap.reboot.dominio.modelo.FiltrosBusqueda
import com.buap.reboot.presentacion.comun.FragmentModalCompleto

private const val ARG_CATEGORIA = "categoria"
private const val ARG_ESTADO = "estado"
private const val ARG_CIUDAD = "ciudad"
private const val ARG_PRECIO_MINIMO = "precioMinimo"
private const val ARG_PRECIO_MAXIMO = "precioMaximo"

const val RESULTADO_FILTROS = "resultado_filtros"

class FiltrosModalFragment :
    FragmentModalCompleto<FragmentFiltrosModalBinding>(FragmentFiltrosModalBinding::inflate) {

    companion object {
        fun nuevaInstancia(filtros: FiltrosBusqueda) = FiltrosModalFragment().apply {
            arguments = bundleOf(
                ARG_CATEGORIA to filtros.categoria,
                ARG_ESTADO to filtros.estadoArticulo?.etiqueta,
                ARG_CIUDAD to filtros.ciudad,
                ARG_PRECIO_MINIMO to filtros.precioMinimo,
                ARG_PRECIO_MAXIMO to filtros.precioMaximo
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { dismiss() }

        binding.campoCategoria.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, resources.getStringArray(R.array.categorias_populares))
        )
        binding.campoEstado.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, resources.getStringArray(R.array.estados_articulo))
        )

        arguments?.getString(ARG_CATEGORIA)?.let { binding.campoCategoria.setText(it, false) }
        arguments?.getString(ARG_ESTADO)?.let { etiqueta ->
            binding.campoEstado.setText(EstadoArticulo.desdeEtiqueta(etiqueta).etiqueta, false)
        }
        binding.campoCiudad.setText(arguments?.getString(ARG_CIUDAD).orEmpty())
        (arguments?.get(ARG_PRECIO_MINIMO) as? Double)?.let { binding.campoPrecioMinimo.setText(it.toString()) }
        (arguments?.get(ARG_PRECIO_MAXIMO) as? Double)?.let { binding.campoPrecioMaximo.setText(it.toString()) }

        binding.botonMostrarResultados.setOnClickListener {
            val estado = binding.campoEstado.text?.toString()?.trim()?.takeIf { it.isNotBlank() }
                ?.let { EstadoArticulo.desdeEtiqueta(it) }
            setFragmentResult(
                RESULTADO_FILTROS,
                bundleOf(
                    ARG_CATEGORIA to binding.campoCategoria.text?.toString()?.trim()?.takeIf { it.isNotBlank() },
                    ARG_ESTADO to estado?.etiqueta,
                    ARG_CIUDAD to binding.campoCiudad.text?.toString()?.trim()?.takeIf { it.isNotBlank() },
                    ARG_PRECIO_MINIMO to binding.campoPrecioMinimo.text?.toString()?.toDoubleOrNull(),
                    ARG_PRECIO_MAXIMO to binding.campoPrecioMaximo.text?.toString()?.toDoubleOrNull()
                )
            )
            dismiss()
        }
    }
}
