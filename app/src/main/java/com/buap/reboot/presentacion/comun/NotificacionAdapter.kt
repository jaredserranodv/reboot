package com.buap.reboot.presentacion.comun

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.buap.reboot.R
import com.buap.reboot.databinding.ItemNotificacionBinding
import com.buap.reboot.dominio.modelo.Notificacion
import com.buap.reboot.dominio.modelo.TipoNotificacion

class NotificacionAdapter(
    private val alHacerClic: (Notificacion) -> Unit
) : ListAdapter<Notificacion, NotificacionAdapter.NotificacionViewHolder>(COMPARADOR) {

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): NotificacionViewHolder {
        val binding = ItemNotificacionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NotificacionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificacionViewHolder, position: Int) {
        holder.enlazar(getItem(position))
    }

    inner class NotificacionViewHolder(private val binding: ItemNotificacionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun enlazar(notificacion: Notificacion) {
            binding.tarjeta.titulo = notificacion.titulo
            binding.tarjeta.subtitulo = notificacion.mensaje
            binding.tarjeta.setTextoTrailing(notificacion.fecha)
            val (icono, color) = iconoYColorPara(notificacion.tipo)
            binding.tarjeta.setImagenIconoConFondo(icono, color)
            binding.tarjeta.alpha = if (notificacion.leida) ALPHA_LEIDA else ALPHA_NO_LEIDA
            binding.tarjeta.setOnClickListener { alHacerClic(notificacion) }
        }

        private fun iconoYColorPara(tipo: TipoNotificacion): Pair<Int, Int> {
            val contexto = binding.root.context
            return when (tipo) {
                TipoNotificacion.MENSAJE -> R.drawable.ic_email to contexto.getColor(R.color.reboot_enlace)
                TipoNotificacion.OFERTA -> R.drawable.ic_label to contexto.getColor(R.color.reboot_acento)
                TipoNotificacion.PAGO_CONFIRMADO -> R.drawable.ic_check to contexto.getColor(R.color.reboot_exito)
                TipoNotificacion.ENVIO -> R.drawable.ic_camion to contexto.getColor(R.color.reboot_enlace)
                TipoNotificacion.RECORDATORIO -> R.drawable.ic_calendar to contexto.getColor(R.color.reboot_recordatorio)
            }
        }
    }

    companion object {
        private const val ALPHA_LEIDA = 0.5f
        private const val ALPHA_NO_LEIDA = 1.0f

        private val COMPARADOR = object : DiffUtil.ItemCallback<Notificacion>() {
            override fun areItemsTheSame(anterior: Notificacion, nuevo: Notificacion) = anterior.id == nuevo.id
            override fun areContentsTheSame(anterior: Notificacion, nuevo: Notificacion) = anterior == nuevo
        }
    }
}
