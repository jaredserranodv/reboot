package com.buap.reboot.presentacion.carrito

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.buap.reboot.R
import com.buap.reboot.databinding.FragmentCarritoBinding
import com.buap.reboot.presentacion.comun.FabricaViewModel
import com.buap.reboot.presentacion.comun.FragmentBase

class CarritoFragment : FragmentBase<FragmentCarritoBinding>(FragmentCarritoBinding::inflate) {

    private val viewModel: CarritoViewModel by viewModels {
        FabricaViewModel {
            CarritoViewModel(
                inyector.obtenerCarritoCasoUso,
                inyector.quitarDelCarritoCasoUso,
                inyector.obtenerSesionActualCasoUso
            )
        }
    }

    private val adapter = CarritoAdapter(alHacerClicQuitar = {
        viewModel.quitar(it.id)
        (activity as? com.buap.reboot.MainActivity)?.actualizarBadgeCarrito()
    })

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.listaCarrito.layoutManager = LinearLayoutManager(requireContext())
        binding.listaCarrito.adapter = adapter

        binding.botonPagar.setOnClickListener {
            findNavController().navigate(
                R.id.accion_carrito_a_pago,
                Bundle().apply {
                    putLong("idArticulo", 0L)
                    putBoolean("desdeCarrito", true)
                }
            )
        }

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.indicadorCarga.visibility = if (estado.cargando) View.VISIBLE else View.GONE
            adapter.submitList(estado.articulos)
            binding.textoVacio.visibility = if (!estado.cargando && estado.articulos.isEmpty()) View.VISIBLE else View.GONE
            binding.botonPagar.isEnabled = estado.articulos.isNotEmpty()
        }

        viewModel.cargar()
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargar()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) viewModel.cargar()
    }
}
