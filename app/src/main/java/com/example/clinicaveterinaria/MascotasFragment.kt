package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MascotasFragment : Fragment() {

    private lateinit var lista: LinearLayout
    private lateinit var buscar: EditText
    private lateinit var menuOpciones: ConstraintLayout

    private val mascotasData = listOf(
        listOf("Manchas", "canino", "labrador", "23/12/24", "Blanco con manchas negras", "2"),
        listOf("Luna", "felino", "siames", "10/05/23", "Gris", "3"),
        listOf("Rocky", "canino", "pastor aleman", "15/01/22", "Negro y cafe", "4"),
        listOf("Milo", "canino", "poodle", "05/08/25", "Blanco", "5")
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mascotas, container, false)

        lista = view.findViewById(R.id.listaMascotas)
        buscar = view.findViewById(R.id.txtBuscar)
        menuOpciones = view.findViewById(R.id.menuOpciones)

        view.findViewById<FloatingActionButton>(R.id.fabAgregarMascota)?.setOnClickListener {
            startActivity(Intent(requireContext(), activity_nueva_mascota::class.java))
        }

        view.findViewById<TextView>(R.id.btnVolverInicio)?.setOnClickListener {
            (activity as? MenuPrincipal)?.selectTab(R.id.nav_home)
        }

        view.findViewById<ImageView>(R.id.imgLogoVeterinaria)?.setOnClickListener {
            (activity as? MenuPrincipal)?.selectTab(R.id.nav_home)
        }

        view.findViewById<TextView>(R.id.btnMenu)?.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        view.findViewById<TextView>(R.id.menuNuevoCliente)?.setOnClickListener {
            menuOpciones.visibility = View.GONE
            startActivity(Intent(requireContext(), activity_nuevo_cliente::class.java))
        }

        view.findViewById<TextView>(R.id.menuNuevaMascota)?.setOnClickListener {
            menuOpciones.visibility = View.GONE
            startActivity(Intent(requireContext(), activity_nueva_mascota::class.java))
        }

        view.findViewById<TextView>(R.id.menuNuevoDiagnostico)?.setOnClickListener {
            menuOpciones.visibility = View.GONE
            startActivity(Intent(requireContext(), activity_nuevo_diagnostico::class.java))
        }

        view.findViewById<TextView>(R.id.menuAjustes)?.setOnClickListener {
            menuOpciones.visibility = View.GONE
            startActivity(Intent(requireContext(), activity_ajustes::class.java))
        }

        buscar.doAfterTextChanged { cargarMascotas() }

        cargarMascotas()
        return view
    }

    override fun onResume() {
        super.onResume()
        cargarMascotas()
    }

    private fun cargarMascotas() {
        if (!::lista.isInitialized || !isAdded) return
        val query = buscar.text.toString().trim().lowercase()
        lista.removeAllViews()

        val filtradas = if (query.isEmpty()) {
            mascotasData
        } else {
            mascotasData.filter { m ->
                m[0].lowercase().contains(query) ||
                m[1].lowercase().contains(query) ||
                m[2].lowercase().contains(query) ||
                m[4].lowercase().contains(query)
            }
        }

        if (filtradas.isEmpty()) {
            val mensaje = TextView(requireContext())
            mensaje.text = "No se encontraron mascotas"
            mensaje.setTextColor(android.graphics.Color.parseColor("#315851"))
            mensaje.setPadding(12, 24, 12, 24)
            lista.addView(mensaje)
            return
        }

        for (m in filtradas) {
            val tarjeta = layoutInflater.inflate(R.layout.item_mascota, lista, false)
            tarjeta.findViewById<TextView>(R.id.txtNombreMascota)?.text = m[0]
            tarjeta.findViewById<TextView>(R.id.txtEspecie)?.text = "Especie: ${m[1]}"
            tarjeta.findViewById<TextView>(R.id.txtRaza)?.text = "Raza: ${m[2]}"
            tarjeta.findViewById<TextView>(R.id.txtFechaNacimiento)?.text = "Fecha de nacimiento: ${m[3]}"
            tarjeta.findViewById<TextView>(R.id.txtColor)?.text = "Color: ${m[4]}"
            tarjeta.findViewById<TextView>(R.id.txtChip)?.text = "Chip: ${m[5]}"
            tarjeta.findViewById<Button>(R.id.btnEditar)?.setOnClickListener {
                startActivity(Intent(requireContext(), activity_editar_mascota::class.java))
            }
            tarjeta.findViewById<Button>(R.id.btnEliminar)?.setOnClickListener {
                startActivity(Intent(requireContext(), activity_eliminar_registro::class.java))
            }
            tarjeta.setOnClickListener {
                startActivity(Intent(requireContext(), activity_buscar_diagnostico::class.java))
            }
            lista.addView(tarjeta)
        }
    }
}
