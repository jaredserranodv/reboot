package com.buap.reboot.presentacion.detalleArticulo

import android.os.Bundle
import android.view.GestureDetector
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import androidx.core.os.bundleOf
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.buap.reboot.R
import com.buap.reboot.databinding.FragmentVisorImagenBinding
import com.buap.reboot.presentacion.comun.FragmentModalCompleto
import com.github.chrisbanes.photoview.PhotoView

private const val ARG_RUTAS = "rutas"
private const val ARG_POSICION_INICIAL = "posicionInicial"
private const val UMBRAL_SWIPE_CERRAR = 150

class VisorImagenFragment : FragmentModalCompleto<FragmentVisorImagenBinding>(FragmentVisorImagenBinding::inflate) {

    companion object {
        fun nuevaInstancia(rutas: List<String>, posicionInicial: Int) = VisorImagenFragment().apply {
            arguments = bundleOf(
                ARG_RUTAS to ArrayList(rutas),
                ARG_POSICION_INICIAL to posicionInicial
            )
        }
    }

    private val rutas: List<String> get() = arguments?.getStringArrayList(ARG_RUTAS).orEmpty()
    private val posicionInicial: Int get() = arguments?.getInt(ARG_POSICION_INICIAL) ?: 0

    private var yInicialSwipe: Float? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = ImagenCarruselAdapter(scaleType = android.widget.ImageView.ScaleType.FIT_CENTER, conZoom = true)
        adapter.actualizar(rutas)
        binding.carruselVisor.adapter = adapter
        binding.carruselVisor.setCurrentItem(posicionInicial, false)

        actualizarContador(posicionInicial)
        binding.carruselVisor.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) = actualizarContador(position)
        })

        binding.botonCerrarVisor.setOnClickListener { dismiss() }

        // El boton de regreso del sistema debe cerrar el visor, igual que la X.
        dialog?.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                dismiss()
                true
            } else {
                false
            }
        }

        val recyclerInterno = binding.carruselVisor.getChildAt(0) as? RecyclerView

        // Swipe hacia abajo para cerrar. Se detecta sobre el RecyclerView interno del ViewPager2
        // sin devolver true en ACTION_DOWN/MOVE, para no robarle el gesto horizontal al carrusel.
        recyclerInterno?.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> yInicialSwipe = event.rawY
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    val inicial = yInicialSwipe
                    yInicialSwipe = null
                    if (inicial != null && event.rawY - inicial > UMBRAL_SWIPE_CERRAR) dismiss()
                }
            }
            false
        }

        // Zoom con doble tap: se engancha explicitamente via setScale en vez de depender del
        // comportamiento por defecto de PhotoView, para controlar el punto de anclaje del zoom.
        // Se configura via addOnChildAttachStateChangeListener (no en el onBindViewHolder del
        // adapter) para apuntar siempre a la vista realmente adjunta a la ventana, tanto en la
        // pagina inicial como en cualquier otra a la que se haga swipe despues.
        recyclerInterno?.addOnChildAttachStateChangeListener(object : RecyclerView.OnChildAttachStateChangeListener {
            override fun onChildViewAttachedToWindow(vista: View) {
                (vista as? PhotoView)?.let(::configurarDobleTapParaZoom)
            }
            override fun onChildViewDetachedFromWindow(vista: View) = Unit
        })
    }

    private fun configurarDobleTapParaZoom(photoView: PhotoView) {
        photoView.setOnDoubleTapListener(object : GestureDetector.OnDoubleTapListener {
            override fun onSingleTapConfirmed(e: MotionEvent) = false
            override fun onDoubleTapEvent(e: MotionEvent) = false
            override fun onDoubleTap(e: MotionEvent): Boolean {
                val objetivo = if (photoView.scale < photoView.mediumScale) photoView.mediumScale else photoView.minimumScale
                photoView.setScale(objetivo, e.x, e.y, true)
                return true
            }
        })
    }

    private fun actualizarContador(posicion: Int) {
        binding.contadorVisor.text = getString(R.string.visor_contador_formato, posicion + 1, rutas.size)
    }
}
