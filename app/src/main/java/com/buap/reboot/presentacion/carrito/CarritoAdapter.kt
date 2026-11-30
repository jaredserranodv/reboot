package com.buap.reboot.presentacion.carrito

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.buap.reboot.databinding.ItemCarritoBinding
import com.buap.reboot.dominio.modelo.Articulo
import com.buap.reboot.dominio.modelo.fotoPrincipal
import com.buap.reboot.presentacion.comun.cargarFotoArticulo

private const val ALPHA_NO_SELECCIONADO = 0.5f
private const val ALPHA_SELECCIONADO = 1.0f

class CarritoAdapter(
    private val alHacerClicQuitar: (Articulo) -> Unit,
    private val alAlternarSeleccion: (Articulo) -> Unit,
    private val alIncrementarCantidad: (Articulo) -> Unit,
    private val alDecrementarCantidad: (Articulo) -> Unit
) : ListAdapter<Articulo, CarritoAdapter.CarritoViewHolder>(COMPARADOR) {

    private var idsSeleccionados: Set<Long> = emptySet()
    private var cantidadesSeleccionadas: Map<Long, Int> = emptyMap()

    fun actualizarSeleccion(nuevosIds: Set<Long>) {
        idsSeleccionados = nuevosIds
        notifyDataSetChanged()
    }

    fun actualizarCantidades(nuevasCantidades: Map<Long, Int>) {
        cantidadesSeleccionadas = nuevasCantidades
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): CarritoViewHolder {
        val binding = ItemCarritoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CarritoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CarritoViewHolder, position: Int) {
        holder.enlazar(getItem(position))
    }

    inner class CarritoViewHolder(private val binding: ItemCarritoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun enlazar(articulo: Articulo) {
            val seleccionado = articulo.id in idsSeleccionados
            val cantidad = cantidadesSeleccionadas[articulo.id] ?: 1

            binding.tituloArticulo.text = articulo.titulo
            binding.precioArticulo.text = "$${(articulo.precio * cantidad).toInt()}"
            binding.imagenArticulo.setImageDrawable(null)
            binding.imagenArticulo.cargarFotoArticulo(articulo.fotoPrincipal)
            binding.root.alpha = if (seleccionado) ALPHA_SELECCIONADO else ALPHA_NO_SELECCIONADO

            binding.casillaSeleccionar.setOnCheckedChangeListener(null)
            binding.casillaSeleccionar.isChecked = seleccionado
            binding.casillaSeleccionar.setOnCheckedChangeListener { _, _ -> alAlternarSeleccion(articulo) }

            // Articulo unico (caso comun de segunda mano): no hay nada que elegir, se omite el stepper.
            binding.contenedorCantidad.visibility = if (articulo.cantidadDisponible > 1) View.VISIBLE else View.GONE
            binding.textoCantidad.text = cantidad.toString()
            binding.botonMenosCantidad.isEnabled = cantidad > 1
            binding.botonMasCantidad.isEnabled = cantidad < articulo.cantidadDisponible
            binding.botonMenosCantidad.setOnClickListener { alDecrementarCantidad(articulo) }
            binding.botonMasCantidad.setOnClickListener { alIncrementarCantidad(articulo) }

            binding.botonQuitar.setOnClickListener { alHacerClicQuitar(articulo) }
        }
    }

    companion object {
        private val COMPARADOR = object : DiffUtil.ItemCallback<Articulo>() {
            override fun areItemsTheSame(anterior: Articulo, nuevo: Articulo) = anterior.id == nuevo.id
            override fun areContentsTheSame(anterior: Articulo, nuevo: Articulo) = anterior == nuevo
        }
    }
}
