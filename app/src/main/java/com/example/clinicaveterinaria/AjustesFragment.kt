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
import androidx.fragment.app.Fragment

class AjustesFragment : Fragment() {
    private var userId: Int = 1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val root = inflater.inflate(R.layout.fragment_ajustes, container, false)
        root.findViewById<View>(R.id.btnVolverInicio).setOnClickListener {
            (activity as? MenuPrincipal)?.selectTab(R.id.nav_home)
        }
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
        val txtCorreo = root.findViewById<EditText>(R.id.txtCorreoAjustes)
        val txtUsuario = root.findViewById<EditText>(R.id.txtUsuarioAjustes)
        val txtContrasenaActual = root.findViewById<EditText>(R.id.txtContrasenaActual)
        val txtNuevaContrasena = root.findViewById<EditText>(R.id.txtNuevaContrasena)
        val txtConfirmarContrasena = root.findViewById<EditText>(R.id.txtConfirmarContrasena)

        val db = DatabaseHelper(requireContext())
        try {
            val personal = db.obtenerPersonal(userId)
            if (personal != null) {
                txtNombre.setText(personal.nombre)
                txtApellidos.setText(personal.apellidos)
                txtCorreo.setText(personal.correo)
                txtUsuario.setText(personal.usuario)
            }
        } finally {
            db.close()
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
            val correo = txtCorreo.text.toString().trim()
            val usuario = txtUsuario.text.toString().trim()
            val passActual = txtContrasenaActual.text.toString()
            val passNueva = txtNuevaContrasena.text.toString()
            val passConfirmar = txtConfirmarContrasena.text.toString()

            if (nombre.isEmpty() || apellidos.isEmpty() || correo.isEmpty() || usuario.isEmpty() || passActual.isEmpty()) {
                Toast.makeText(requireContext(), R.string.cliente_campo_requerido, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (passNueva.isNotEmpty() && passNueva != passConfirmar) {
                txtConfirmarContrasena.error = getString(R.string.ui_lbl_confirmar_contrasena_text)
                Toast.makeText(requireContext(), "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dbUpdate = DatabaseHelper(requireContext())
            val success = try {
                dbUpdate.actualizarPersonal(userId, nombre, apellidos, correo, usuario, passActual, if (passNueva.isNotEmpty()) passNueva else null)
            } finally {
                dbUpdate.close()
            }

            if (success) {
                Toast.makeText(requireContext(), R.string.cliente_actualizado, Toast.LENGTH_SHORT).show()
                txtContrasenaActual.setText("")
                txtNuevaContrasena.setText("")
                txtConfirmarContrasena.setText("")
            } else {
                Toast.makeText(requireContext(), "No se pudo actualizar. Verifica tu contraseña actual.", Toast.LENGTH_LONG).show()
                txtContrasenaActual.error = "Contraseña incorrecta"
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

        return root
    }
}
