package com.buap.reboot.presentacion.busqueda

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.buap.reboot.R
import com.buap.reboot.databinding.ItemCategoriaGridBinding

private val IMAGENES_POR_CATEGORIA = mapOf(
    "Celulares" to R.drawable.movil,
    "Laptops" to R.drawable.laptop,
    "Audio" to R.drawable.audifonos,
    "Gaming" to R.drawable.gaming,
    "Televisores" to R.drawable.tv,
    "Accesorios" to R.drawable.accesorios
)
private val IMAGEN_GENERICA = R.drawable.ic_label

class CategoriaAdapter(
    private val categorias: List<String>,
    private val alHacerClic: (String) -> Unit
) : RecyclerView.Adapter<CategoriaAdapter.CategoriaViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): CategoriaViewHolder {
        val binding = ItemCategoriaGridBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CategoriaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoriaViewHolder, position: Int) {
        holder.enlazar(categorias[position])
    }

    override fun getItemCount(): Int = categorias.size

    inner class CategoriaViewHolder(private val binding: ItemCategoriaGridBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun enlazar(categoria: String) {
            binding.nombreCategoria.text = categoria
            binding.imagenCategoria.setImageResource(IMAGENES_POR_CATEGORIA[categoria] ?: IMAGEN_GENERICA)
            binding.root.setOnClickListener { alHacerClic(categoria) }
        }
    }
}
