package com.buap.reboot.presentacion.editarPerfil

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.buap.reboot.R
import com.buap.reboot.databinding.FragmentEditarPerfilBinding
import com.buap.reboot.presentacion.comun.FabricaViewModel
import com.buap.reboot.presentacion.comun.FragmentBase
import com.buap.reboot.presentacion.comun.aplicarMascaraTelefono
import com.buap.reboot.presentacion.comun.tomarPermisoPersistente
import com.buap.reboot.presentacion.comun.textoSoloDigitos

class EditarPerfilFragment : FragmentBase<FragmentEditarPerfilBinding>(FragmentEditarPerfilBinding::inflate) {

    private val viewModel: EditarPerfilViewModel by viewModels {
        FabricaViewModel { EditarPerfilViewModel(inyector.obtenerSesionActualCasoUso, inyector.actualizarPerfilCasoUso) }
    }

    private val seleccionarFoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            requireContext().tomarPermisoPersistente(uri)
            binding.iconoFotoPerfil.apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                imageTintList = null
                setPadding(0, 0, 0, 0)
                setImageURI(uri)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.campoTelefono.aplicarMascaraTelefono()
        binding.iconoFotoPerfil.setOnClickListener { seleccionarFoto.launch("image/*") }
        binding.iconoCamara.setOnClickListener { seleccionarFoto.launch("image/*") }

        binding.botonGuardar.setOnClickListener {
            viewModel.guardar(
                nombreCompleto = binding.campoNombre.text?.toString().orEmpty(),
                telefono = binding.campoTelefono.textoSoloDigitos()
            )
        }

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.indicadorCarga.visibility = if (estado.cargando) View.VISIBLE else View.GONE
            binding.botonGuardar.isEnabled = !estado.cargando

            estado.usuario?.let { usuario ->
                if (binding.campoNombre.text.isNullOrEmpty()) binding.campoNombre.setText(usuario.nombreCompleto)
                if (binding.campoTelefono.text.isNullOrEmpty()) binding.campoTelefono.setText(usuario.telefono)
                binding.campoCorreo.setText(usuario.correo)
            }
            estado.error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }

            if (estado.guardadoExitosamente) {
                Toast.makeText(requireContext(), R.string.editar_perfil_guardado, Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }

        viewModel.cargar()
    }
}
