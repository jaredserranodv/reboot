package com.buap.reboot.presentacion.comun

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.viewbinding.ViewBinding
import com.buap.reboot.R

/** Base para modales a pantalla completa (estilo Amazon), reutilizable por cualquier pantalla. */
abstract class FragmentModalCompleto<B : ViewBinding>(
    private val enlazar: (LayoutInflater, ViewGroup?, Boolean) -> B
) : DialogFragment() {

    private var _binding: B? = null
    protected val binding: B get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog =
        Dialog(requireContext(), R.style.Theme_Reboot_ModalFullScreen).apply {
            window?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ) = enlazar(inflater, container, false).also { _binding = it }.root

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
