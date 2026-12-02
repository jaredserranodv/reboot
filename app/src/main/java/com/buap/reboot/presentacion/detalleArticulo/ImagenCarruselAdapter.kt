package com.buap.reboot.presentacion.detalleArticulo

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.buap.reboot.R
import com.buap.reboot.presentacion.comun.cargarFotoArticulo

class ImagenCarruselAdapter(
    private val scaleType: ImageView.ScaleType = ImageView.ScaleType.CENTER_CROP,
    private val conZoom: Boolean = false,
    private val alHacerClic: ((posicion: Int) -> Unit)? = null
) : RecyclerView.Adapter<ImagenCarruselAdapter.ImagenViewHolder>() {

    private var rutas: List<String> = emptyList()

    fun actualizar(nuevasRutas: List<String>) {
        rutas = nuevasRutas
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): ImagenViewHolder {
        // PhotoView extiende ImageView y trae pinch-zoom/doble tap integrados; solo se usa en el
        // visor a pantalla completa, no en el carrusel de miniaturas, para no pelear con el swipe
        // horizontal del ViewPager2 del detalle de articulo.
        val layout = if (conZoom) R.layout.item_imagen_visor else R.layout.item_imagen_carrusel
        val vista = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return ImagenViewHolder(vista as ImageView)
    }

    override fun onBindViewHolder(holder: ImagenViewHolder, position: Int) {
        holder.imagen.scaleType = scaleType
        holder.imagen.setImageDrawable(null)
        holder.imagen.cargarFotoArticulo(rutas[position])
        holder.imagen.setOnClickListener { alHacerClic?.invoke(holder.bindingAdapterPosition) }
    }

    override fun getItemCount(): Int = rutas.size

    class ImagenViewHolder(val imagen: ImageView) : RecyclerView.ViewHolder(imagen)
}
