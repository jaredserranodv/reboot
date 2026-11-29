package com.buap.reboot.presentacion.carrito

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.buap.reboot.databinding.ItemCarritoBinding
import com.buap.reboot.dominio.modelo.Articulo
import com.buap.reboot.presentacion.comun.cargarFotoArticulo

class CarritoAdapter(
    private val alHacerClicQuitar: (Articulo) -> Unit
) : ListAdapter<Articulo, CarritoAdapter.CarritoViewHolder>(COMPARADOR) {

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
            binding.tituloArticulo.text = articulo.titulo
            binding.precioArticulo.text = "$${articulo.precio.toInt()}"
            binding.imagenArticulo.setImageDrawable(null)
            binding.imagenArticulo.cargarFotoArticulo(articulo.rutaImagen)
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
