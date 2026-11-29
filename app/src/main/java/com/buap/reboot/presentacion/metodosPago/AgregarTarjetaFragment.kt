package com.buap.reboot.presentacion.metodosPago

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.buap.reboot.R
import com.buap.reboot.databinding.FragmentAgregarTarjetaBinding
import com.buap.reboot.presentacion.comun.FabricaViewModel
import com.buap.reboot.presentacion.comun.FragmentBase
import com.buap.reboot.presentacion.comun.MarcaTarjeta
import com.buap.reboot.presentacion.comun.aplicarMascaraTarjeta
import com.buap.reboot.presentacion.comun.aplicarMascaraFechaVencimiento
import com.buap.reboot.presentacion.comun.detectarMarcaTarjeta
import com.buap.reboot.presentacion.comun.textoSoloDigitos

class AgregarTarjetaFragment : FragmentBase<FragmentAgregarTarjetaBinding>(FragmentAgregarTarjetaBinding::inflate) {

    private val viewModel: AgregarTarjetaViewModel by viewModels {
        FabricaViewModel { AgregarTarjetaViewModel(inyector.agregarMetodoPagoCasoUso, inyector.obtenerSesionActualCasoUso) }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.campoNumero.aplicarMascaraTarjeta()
        binding.campoVencimiento.aplicarMascaraFechaVencimiento()
        binding.campoNumero.doAfterTextChanged { actualizarIconoMarca(it?.toString().orEmpty()) }

        binding.botonGuardar.setOnClickListener {
            viewModel.guardar(
                numeroTarjeta = binding.campoNumero.textoSoloDigitos(),
                vencimiento = binding.campoVencimiento.text?.toString().orEmpty(),
                cvv = binding.campoCvv.text?.toString().orEmpty(),
                esPredeterminada = binding.casillaPredeterminado.isChecked
            )
        }

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.indicadorCarga.visibility = if (estado.cargando) View.VISIBLE else View.GONE
            binding.botonGuardar.isEnabled = !estado.cargando

            estado.error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }

            if (estado.guardadaExitosamente) {
                findNavController().popBackStack()
            }
        }
    }

    private fun actualizarIconoMarca(numero: String) {
        val marca = detectarMarcaTarjeta(numero)
        binding.contenedorNumero.setStartIconTintList(
            if (marca == MarcaTarjeta.DESCONOCIDA) {
                androidx.core.content.ContextCompat.getColorStateList(requireContext(), R.color.icono_campo)
            } else {
                null
            }
        )
        binding.contenedorNumero.setStartIconDrawable(
            when (marca) {
                MarcaTarjeta.VISA -> R.drawable.ic_card_visa
                MarcaTarjeta.MASTERCARD -> R.drawable.ic_card_mastercard
                MarcaTarjeta.AMEX -> R.drawable.ic_card_amex
                MarcaTarjeta.DESCONOCIDA -> R.drawable.ic_credit_card
            }
        )
    }
}
