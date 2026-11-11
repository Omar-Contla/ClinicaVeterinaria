package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment

class AjustesFragment : Fragment() {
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

        guardar.setOnClickListener { (activity as? MenuPrincipal)?.selectTab(R.id.nav_home) }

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
