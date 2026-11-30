package com.buap.reboot.presentacion.detalleArticulo

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.buap.reboot.R
import com.buap.reboot.databinding.FragmentDetalleArticuloBinding
import com.buap.reboot.presentacion.comun.FabricaViewModel
import com.buap.reboot.presentacion.comun.FragmentBase
import com.google.android.material.tabs.TabLayoutMediator

class DetalleArticuloFragment :
    FragmentBase<FragmentDetalleArticuloBinding>(FragmentDetalleArticuloBinding::inflate) {

    private val viewModel: DetalleArticuloViewModel by viewModels {
        FabricaViewModel { DetalleArticuloViewModel(inyector.obtenerDetalleArticuloCasoUso) }
    }

    private val idArticulo: Long get() = arguments?.getLong("idArticulo") ?: 0L
    private var mediadorIndicador: TabLayoutMediator? = null
    private var rutasImagenesActuales: List<String> = emptyList()

    private val adapterCarrusel = ImagenCarruselAdapter(alHacerClic = { posicion ->
        VisorImagenFragment.nuevaInstancia(rutasImagenesActuales, posicion).show(parentFragmentManager, "VisorImagenFragment")
    })

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.carruselImagenes.adapter = adapterCarrusel

        binding.botonComprarAhora.setOnClickListener {
            findNavController().navigate(
                R.id.accion_detalle_a_pago,
                Bundle().apply { putLong("idArticulo", idArticulo) }
            )
        }

        binding.botonAgregarAlCarrito.setOnClickListener {
            val idUsuario = inyector.obtenerSesionActualCasoUso.ejecutar()?.id
            if (idUsuario == null) {
                Toast.makeText(requireContext(), "No hay sesion activa", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            inyector.agregarAlCarritoCasoUso.ejecutar(idUsuario, idArticulo)
            Toast.makeText(requireContext(), R.string.carrito_articulo_agregado, Toast.LENGTH_SHORT).show()
            (activity as? com.buap.reboot.MainActivity)?.actualizarBadgeCarrito()
        }

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.indicadorCarga.visibility = if (estado.cargando) View.VISIBLE else View.GONE

            estado.detalle?.let { detalle ->
                binding.tituloArticulo.text = detalle.articulo.titulo
                binding.precioArticulo.text = "$${detalle.articulo.precio.toInt()}"
                binding.descripcionArticulo.text = detalle.articulo.descripcion
                binding.nombreVendedor.text = detalle.nombreVendedor
                binding.ratingVendedor.rating = detalle.ratingVendedor

                rutasImagenesActuales = detalle.articulo.rutasImagenes
                adapterCarrusel.actualizar(detalle.articulo.rutasImagenes)
                mediadorIndicador?.detach()
                binding.indicadorCarrusel.visibility = if (detalle.articulo.rutasImagenes.size > 1) View.VISIBLE else View.GONE
                if (detalle.articulo.rutasImagenes.size > 1) {
                    mediadorIndicador = TabLayoutMediator(binding.indicadorCarrusel, binding.carruselImagenes) { _, _ -> }
                    mediadorIndicador?.attach()
                }
            }
        }

        viewModel.cargar(idArticulo)
    }
}
