package com.buap.reboot.presentacion.seguimientoPedido

import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.buap.reboot.R
import com.buap.reboot.databinding.FragmentSeguimientoPedidoBinding
import com.buap.reboot.databinding.ItemPasoTimelineBinding
import com.buap.reboot.dominio.modelo.EstadoTransaccion
import com.buap.reboot.dominio.modelo.SeguimientoPedido
import com.buap.reboot.presentacion.comun.FabricaViewModel
import com.buap.reboot.presentacion.comun.FragmentBase
import com.buap.reboot.dominio.modelo.fotoPrincipal
import com.buap.reboot.presentacion.comun.cargarFotoArticulo
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val FORMATO_ENTREGA = DateTimeFormatter.ofPattern("dd/MM HH:mm")

class SeguimientoPedidoFragment :
    FragmentBase<FragmentSeguimientoPedidoBinding>(FragmentSeguimientoPedidoBinding::inflate) {

    private val viewModel: SeguimientoPedidoViewModel by viewModels {
        FabricaViewModel { SeguimientoPedidoViewModel(inyector.obtenerEstadoPedidoCasoUso) }
    }

    private val idTransaccion: Long get() = arguments?.getLong("idTransaccion") ?: 0L

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.indicadorCarga.visibility = if (estado.cargando) View.VISIBLE else View.GONE
            estado.seguimiento?.let { mostrarSeguimiento(it) }
            estado.error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
        }

        viewModel.cargar(idTransaccion)
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargar(idTransaccion)
    }

    private fun mostrarSeguimiento(seguimiento: SeguimientoPedido) {
        binding.imagenArticulo.cargarFotoArticulo(seguimiento.articulo.fotoPrincipal)
        binding.tituloArticulo.text = seguimiento.articulo.titulo
        binding.precioArticulo.text = "$${seguimiento.totalPagado.toInt()}"
        binding.entregaEstimada.text = getString(R.string.seguimiento_entrega_estimada, formatearFechaEntrega(seguimiento.fechaEntregaEstimada))

        enlazarPaso(binding.pasoConfirmado, EstadoTransaccion.CONFIRMADA, R.drawable.ic_check, R.string.seguimiento_paso_confirmado, seguimiento.estado)
        enlazarPaso(binding.pasoPreparando, EstadoTransaccion.PREPARANDO, R.drawable.ic_caja, R.string.seguimiento_paso_preparando, seguimiento.estado)
        enlazarPaso(binding.pasoEnCamino, EstadoTransaccion.EN_CAMINO, R.drawable.ic_camion, R.string.seguimiento_paso_en_camino, seguimiento.estado)
        enlazarPaso(binding.pasoEntregado, EstadoTransaccion.ENTREGADA, R.drawable.ic_check, R.string.seguimiento_paso_entregado, seguimiento.estado)
    }

    private fun enlazarPaso(
        paso: ItemPasoTimelineBinding,
        estadoPaso: EstadoTransaccion,
        icono: Int,
        tituloResId: Int,
        estadoActual: EstadoTransaccion
    ) {
        val completadoOActual = estadoPaso.ordinal <= estadoActual.ordinal
        val esActual = estadoPaso == estadoActual

        paso.iconoPaso.setImageResource(icono)
        paso.iconoPaso.backgroundTintList = ContextCompat.getColorStateList(
            requireContext(),
            if (completadoOActual) R.color.reboot_exito else R.color.reboot_borde_campo
        )
        paso.tituloPaso.text = getString(tituloResId)
        paso.tituloPaso.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                if (completadoOActual) R.color.reboot_texto_principal else R.color.reboot_texto_secundario
            )
        )
        paso.tituloPaso.setTypeface(paso.tituloPaso.typeface, if (esActual) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun formatearFechaEntrega(fechaIso: String): String =
        try {
            LocalDateTime.parse(fechaIso).format(FORMATO_ENTREGA)
        } catch (e: Exception) {
            fechaIso
        }
}
