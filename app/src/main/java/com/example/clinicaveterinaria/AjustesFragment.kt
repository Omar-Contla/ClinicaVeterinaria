package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment

class AjustesFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val root = inflater.inflate(R.layout.fragment_ajustes, container, false)
        val logo = root.findViewById<ImageView>(R.id.imgLogoVeterinaria)
        val menuNuevoCliente = root.findViewById<TextView>(R.id.menuNuevoCliente)
        val menuOpciones = root.findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevaMascota = root.findViewById<TextView>(R.id.menuNuevaMascota)
        val menuNuevoDiagnostico = root.findViewById<TextView>(R.id.menuNuevoDiagnostico)
        val guardar = root.findViewById<Button>(R.id.btnGuardar)
        val cerrarSesion = root.findViewById<Button>(R.id.btnCerrarSesion)
        val abrirMenu = root.findViewById<TextView>(R.id.btnMenu)
        val menuAjustes = root.findViewById<TextView>(R.id.menuAjustes)

        val txtNombre = root.findViewById<EditText>(R.id.txtNombreAjustes)
        val txtApellidos = root.findViewById<EditText>(R.id.txtApellidosAjustes)
        val txtDireccion = root.findViewById<EditText>(R.id.txtDireccionAjustes)
        val txtTelefono = root.findViewById<EditText>(R.id.txtTelefonoAjustes)
        val txtCorreo = root.findViewById<EditText>(R.id.txtCorreoAjustes)
        val txtUsuario = root.findViewById<EditText>(R.id.txtUsuarioAjustes)

        val sesion = requireContext().getSharedPreferences("sesion_clinica", android.content.Context.MODE_PRIVATE)
        val idAnterior = sesion.getInt("id_personal", -1)
        val db = DatabaseHelper(requireContext())
        val (userId, personal) = db.use {
            val id = it.resolverIdPersonalDeSesion(idAnterior)
            id to it.obtenerPersonal(id)
        }
        if (personal != null && userId != idAnterior) {
            sesion.edit().putInt("id_personal", userId).apply()
        }
        var usuarioGuardado = personal?.usuario.orEmpty()
        var correoGuardado = personal?.correo.orEmpty().trim()
        if (personal == null) {
            guardar.isEnabled = false
            Toast.makeText(requireContext(), R.string.ajustes_iniciar_sesion, Toast.LENGTH_LONG).show()
        } else if (savedInstanceState == null || userId != idAnterior) {
            txtNombre.setText(personal.nombre)
            txtApellidos.setText(personal.apellidos)
            txtDireccion.setText(personal.direccion)
            txtTelefono.setText(personal.telefono)
            txtCorreo.setText(personal.correo)
            txtUsuario.setText(personal.usuario)
        }

        logo.setOnClickListener { (activity as? MenuPrincipal)?.selectTab(R.id.nav_home) }

        menuNuevoCliente.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityNuevoCliente = Intent(requireContext(), activity_nuevo_cliente::class.java)
            startActivity(activityNuevoCliente)
        }

        menuNuevaMascota.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityNuevaMascota = Intent(requireContext(), activity_nueva_mascota::class.java)
            startActivity(activityNuevaMascota)
        }

        menuNuevoDiagnostico.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityNuevoDiagnostico = Intent(requireContext(), activity_nuevo_diagnostico::class.java)
            startActivity(activityNuevoDiagnostico)
        }

        guardar.setOnClickListener {
            val nombre = txtNombre.text.toString().trim()
            val apellidos = txtApellidos.text.toString().trim()
            val direccion = txtDireccion.text.toString().trim()
            val telefono = txtTelefono.text.toString().trim()
            val correo = txtCorreo.text.toString().trim()
            val usuario = txtUsuario.text.toString().trim()

            if (nombre.isEmpty() || apellidos.isEmpty() || direccion.isEmpty() ||
                telefono.isEmpty() || correo.isEmpty() || usuario.isEmpty()) {
                Toast.makeText(requireContext(), R.string.cliente_campo_requerido, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (correo != correoGuardado && !android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                txtCorreo.error = getString(R.string.cliente_correo_invalido)
                txtCorreo.requestFocus()
                return@setOnClickListener
            }
            if (usuario.any { it.isWhitespace() }) {
                txtUsuario.error = getString(R.string.ajustes_usuario_espacios)
                txtUsuario.requestFocus()
                return@setOnClickListener
            }
            val dbUpdate = DatabaseHelper(requireContext())
            val success = try {
                if (usuario != usuarioGuardado && dbUpdate.usuarioOcupado(usuario, userId)) {
                    txtUsuario.error = getString(R.string.ajustes_usuario_ocupado)
                    txtUsuario.requestFocus()
                    return@setOnClickListener
                }
                dbUpdate.actualizarPerfil(userId, nombre, apellidos, direccion, telefono, correo, usuario)
            } finally {
                dbUpdate.close()
            }

            if (success) {
                usuarioGuardado = usuario
                correoGuardado = correo
                root.requestFocus()
                WindowCompat.getInsetsController(requireActivity().window, root).hide(WindowInsetsCompat.Type.ime())
                Toast.makeText(requireContext(), R.string.ajustes_guardados, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), getString(R.string.perfil_error_guardar), Toast.LENGTH_LONG).show()
            }
        }

        cerrarSesion.setOnClickListener {
            val activityCerrarSesion = Intent(requireContext(), activity_cerrar_sesion::class.java)
            startActivity(activityCerrarSesion)
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        menuAjustes.setOnClickListener {
            menuOpciones.visibility = View.GONE
        }

        root.requestFocus()
        return root
    }
}
