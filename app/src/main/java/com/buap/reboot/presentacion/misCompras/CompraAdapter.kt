package com.buap.reboot.presentacion.misCompras

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.buap.reboot.R
import com.buap.reboot.databinding.ItemCompraBinding
import com.buap.reboot.dominio.modelo.CompraConDetalle
import com.buap.reboot.dominio.modelo.fotoPrincipal
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class CompraAdapter(
    private val alHacerClicResenar: (CompraConDetalle) -> Unit,
    private val alHacerClicVerPedido: (CompraConDetalle) -> Unit
) : ListAdapter<CompraConDetalle, CompraAdapter.CompraViewHolder>(COMPARADOR) {

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): CompraViewHolder {
        val binding = ItemCompraBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CompraViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CompraViewHolder, position: Int) {
        holder.enlazar(getItem(position))
    }

    inner class CompraViewHolder(private val binding: ItemCompraBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun enlazar(compra: CompraConDetalle) {
            binding.tarjeta.cargarImagenArticulo(compra.articulo.fotoPrincipal)
            binding.tarjeta.titulo = compra.articulo.titulo
            binding.tarjeta.subtitulo = "$${compra.articulo.precio.toInt()}"
            binding.tarjeta.setTextoTrailing(textoFechaRelativa(compra.transaccion.fecha))
            binding.tarjeta.limpiarAcciones()
            binding.tarjeta.agregarAccion(binding.root.context.getString(R.string.compras_boton_ver_pedido)) {
                alHacerClicVerPedido(compra)
            }
            if (!compra.tieneResena) {
                binding.tarjeta.agregarAccion(binding.root.context.getString(R.string.compras_boton_resenar)) {
                    alHacerClicResenar(compra)
                }
            }
        }

        private fun textoFechaRelativa(fecha: String): String {
            val dias = ChronoUnit.DAYS.between(LocalDate.parse(fecha), LocalDate.now())
            return when {
                dias <= 0 -> "Comprado hoy"
                dias == 1L -> "Comprado hace 1 dia"
                else -> "Comprado hace $dias dias"
            }
        }
    }

    companion object {
        private val COMPARADOR = object : DiffUtil.ItemCallback<CompraConDetalle>() {
            override fun areItemsTheSame(anterior: CompraConDetalle, nuevo: CompraConDetalle) =
                anterior.transaccion.id == nuevo.transaccion.id
            override fun areContentsTheSame(anterior: CompraConDetalle, nuevo: CompraConDetalle) =
                anterior == nuevo
        }
    }
}
