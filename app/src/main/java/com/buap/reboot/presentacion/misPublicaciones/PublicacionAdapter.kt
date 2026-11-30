package com.buap.reboot.presentacion.misPublicaciones

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.buap.reboot.R
import com.buap.reboot.databinding.ItemPublicacionBinding
import com.buap.reboot.dominio.modelo.Articulo
import com.buap.reboot.dominio.modelo.fotoPrincipal

class PublicacionAdapter(
    private val alHacerClicEditar: (Articulo) -> Unit,
    private val alHacerClicReactivar: (Articulo) -> Unit,
    private val alHacerClicResenarComprador: (Articulo) -> Unit
) : ListAdapter<Articulo, PublicacionAdapter.PublicacionViewHolder>(COMPARADOR) {

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): PublicacionViewHolder {
        val binding = ItemPublicacionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PublicacionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PublicacionViewHolder, position: Int) {
        holder.enlazar(getItem(position))
    }

    inner class PublicacionViewHolder(private val binding: ItemPublicacionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun enlazar(articulo: Articulo) {
            val contexto = binding.root.context
            binding.tarjeta.cargarImagenArticulo(articulo.fotoPrincipal)
            binding.tarjeta.titulo = articulo.titulo
            binding.tarjeta.subtitulo = "$${articulo.precio.toInt()}"
            binding.tarjeta.limpiarAcciones()

            if (articulo.disponible) {
                binding.tarjeta.setTextoTrailing(contexto.getString(R.string.publicaciones_badge_activo), esChip = true)
                binding.tarjeta.agregarAccion(contexto.getString(R.string.publicaciones_boton_editar)) {
                    alHacerClicEditar(articulo)
                }
            } else {
                binding.tarjeta.setTextoTrailing(contexto.getString(R.string.publicaciones_badge_vendido), esChip = true)
                binding.tarjeta.agregarAccion(contexto.getString(R.string.publicaciones_boton_reactivar)) {
                    alHacerClicReactivar(articulo)
                }
                binding.tarjeta.agregarAccion(contexto.getString(R.string.publicaciones_boton_resenar_comprador)) {
                    alHacerClicResenarComprador(articulo)
                }
            }
        }
    }

    companion object {
        private val COMPARADOR = object : DiffUtil.ItemCallback<Articulo>() {
            override fun areItemsTheSame(anterior: Articulo, nuevo: Articulo) = anterior.id == nuevo.id
            override fun areContentsTheSame(anterior: Articulo, nuevo: Articulo) = anterior == nuevo
        }
    }
}
