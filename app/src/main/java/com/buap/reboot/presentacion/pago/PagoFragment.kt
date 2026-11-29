package com.buap.reboot.presentacion.pago

import android.os.Bundle
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.buap.reboot.R
import com.buap.reboot.databinding.FragmentPagoBinding
import com.buap.reboot.presentacion.comun.FabricaViewModel
import com.buap.reboot.presentacion.comun.FragmentBase
import com.buap.reboot.presentacion.comun.MarcaTarjeta
import com.buap.reboot.presentacion.comun.aplicarMascaraFechaVencimiento
import com.buap.reboot.presentacion.comun.aplicarMascaraTarjeta
import com.buap.reboot.presentacion.comun.detectarMarcaTarjeta
import com.buap.reboot.presentacion.comun.textoSoloDigitos

// Offset grande para que los ids de View generados en runtime (RadioButton "nueva tarjeta")
// nunca choquen con un id de metodo de pago (autoincrement de Room, suele ser pequeno) usado como id de View.
private const val OFFSET_ID_METODO_PAGO = 1_000_000

class PagoFragment : FragmentBase<FragmentPagoBinding>(FragmentPagoBinding::inflate) {

    private val idNuevaTarjeta: Int by lazy { View.generateViewId() }

    private val viewModel: PagoViewModel by viewModels {
        FabricaViewModel {
            PagoViewModel(
                inyector.obtenerDetalleArticuloCasoUso,
                inyector.obtenerSesionActualCasoUso,
                inyector.obtenerDireccionPredeterminadaCasoUso,
                inyector.realizarCompraCasoUso,
                inyector.obtenerCarritoCasoUso,
                inyector.vaciarCarritoCasoUso,
                inyector.obtenerMetodosPagoCasoUso,
                inyector.agregarMetodoPagoCasoUso
            )
        }
    }

    private val idArticulo: Long get() = arguments?.getLong("idArticulo") ?: 0L
    private val desdeCarrito: Boolean get() = arguments?.getBoolean("desdeCarrito") ?: false
    private var metodosGuardadosMostrados = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.campoNumeroTarjeta.aplicarMascaraTarjeta()
        binding.campoFechaVencimiento.aplicarMascaraFechaVencimiento()
        binding.campoNumeroTarjeta.doAfterTextChanged { actualizarIconoMarca(it?.toString().orEmpty()) }

        binding.grupoMetodosPago.setOnCheckedChangeListener { _, idSeleccionado ->
            val idMetodo = (idSeleccionado - OFFSET_ID_METODO_PAGO).takeIf { idSeleccionado != idNuevaTarjeta && it > 0 }
            viewModel.seleccionarMetodo(idMetodo?.toLong())
        }

        binding.botonConfirmarPago.setOnClickListener {
            viewModel.confirmarPago(
                idArticulo = idArticulo,
                numeroTarjeta = binding.campoNumeroTarjeta.textoSoloDigitos(),
                fechaVencimiento = binding.campoFechaVencimiento.text?.toString().orEmpty(),
                cvv = binding.campoCvv.text?.toString().orEmpty(),
                direccionEnvio = binding.campoDireccionEnvio.text?.toString().orEmpty(),
                guardarTarjeta = binding.casillaGuardarTarjeta.isChecked
            )
        }

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.indicadorCarga.visibility = if (estado.cargando) View.VISIBLE else View.GONE
            binding.botonConfirmarPago.isEnabled = !estado.cargando

            if (estado.articulo != null || estado.esCarrito) {
                binding.tituloArticulo.text = estado.tituloResumen
                binding.totalPagar.text = "$${estado.totalPagar.toInt()}"
            }
            if (binding.campoDireccionEnvio.text.isNullOrEmpty()) {
                estado.direccionPredeterminada?.let { binding.campoDireccionEnvio.setText(it) }
            }

            if (estado.metodosGuardados.isNotEmpty() && !metodosGuardadosMostrados) {
                metodosGuardadosMostrados = true
                poblarMetodosGuardados(estado)
            }

            val usaTarjetaNueva = estado.usaTarjetaNueva
            binding.contenedorNumeroTarjeta.visibility = if (usaTarjetaNueva) View.VISIBLE else View.GONE
            binding.contenedorFechaVencimiento.visibility = if (usaTarjetaNueva) View.VISIBLE else View.GONE
            binding.casillaGuardarTarjeta.visibility = if (usaTarjetaNueva) View.VISIBLE else View.GONE

            estado.error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }

            if (estado.pagoConfirmado) {
                if (estado.esCarrito) {
                    Toast.makeText(requireContext(), R.string.carrito_compra_confirmada, Toast.LENGTH_SHORT).show()
                    (activity as? com.buap.reboot.MainActivity)?.actualizarBadgeCarrito()
                    findNavController().popBackStack()
                } else {
                    findNavController().navigate(
                        R.id.accion_pago_a_confirmacion,
                        Bundle().apply { putLong("idTransaccion", estado.idTransaccionConfirmada) }
                    )
                }
            }
        }

        viewModel.cargarArticulo(idArticulo, desdeCarrito)
    }

    private fun poblarMetodosGuardados(estado: EstadoPago) {
        binding.grupoMetodosPago.visibility = View.VISIBLE
        binding.grupoMetodosPago.removeAllViews()

        estado.metodosGuardados.forEach { metodo ->
            val radio = RadioButton(requireContext()).apply {
                id = (OFFSET_ID_METODO_PAGO + metodo.id).toInt()
                text = "${metodo.tipoTarjeta.nombreMostrable} •••• ${metodo.ultimosCuatroDigitos}"
            }
            binding.grupoMetodosPago.addView(radio)
        }
        binding.grupoMetodosPago.addView(
            RadioButton(requireContext()).apply {
                id = idNuevaTarjeta
                text = getString(R.string.pago_agregar_nueva_tarjeta)
            }
        )

        val idMarcado = estado.metodoSeleccionadoId?.let { (OFFSET_ID_METODO_PAGO + it).toInt() } ?: idNuevaTarjeta
        binding.grupoMetodosPago.check(idMarcado)
    }

    private fun actualizarIconoMarca(numero: String) {
        val marca = detectarMarcaTarjeta(numero)
        binding.contenedorNumeroTarjeta.setStartIconTintList(
            if (marca == MarcaTarjeta.DESCONOCIDA) {
                ContextCompat.getColorStateList(requireContext(), R.color.icono_campo)
            } else {
                null
            }
        )
        binding.contenedorNumeroTarjeta.setStartIconDrawable(
            when (marca) {
                MarcaTarjeta.VISA -> R.drawable.ic_card_visa
                MarcaTarjeta.MASTERCARD -> R.drawable.ic_card_mastercard
                MarcaTarjeta.AMEX -> R.drawable.ic_card_amex
                MarcaTarjeta.DESCONOCIDA -> R.drawable.ic_credit_card
            }
        )
    }
}
