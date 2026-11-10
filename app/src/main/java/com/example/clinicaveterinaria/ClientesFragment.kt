package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ClientesFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var rvClientes: RecyclerView
    private lateinit var clienteAdapter: ClientesAdapter
    private lateinit var menuOpciones: ConstraintLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_clientes, container, false)
        dbHelper = DatabaseHelper(requireContext())

        rvClientes = rootView.findViewById(R.id.rvClientes)
        rvClientes.layoutManager = LinearLayoutManager(requireContext())
        clienteAdapter = ClientesAdapter(obtenerClientes())
        rvClientes.adapter = clienteAdapter

        menuOpciones = rootView.findViewById(R.id.menuOpciones)

        rootView.findViewById<FloatingActionButton>(R.id.fabAgregarCliente)?.setOnClickListener {
            startActivity(Intent(requireContext(), activity_nuevo_cliente::class.java))
        }

        rootView.findViewById<TextView>(R.id.btnVolverInicio)?.setOnClickListener {
            (activity as? MenuPrincipal)?.selectTab(R.id.nav_home)
        }

        rootView.findViewById<ImageView>(R.id.imgLogoVeterinaria)?.setOnClickListener {
            (activity as? MenuPrincipal)?.selectTab(R.id.nav_home)
        }

        rootView.findViewById<TextView>(R.id.btnMenu)?.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        rootView.findViewById<TextView>(R.id.menuNuevoCliente)?.setOnClickListener {
            menuOpciones.visibility = View.GONE
            startActivity(Intent(requireContext(), activity_nuevo_cliente::class.java))
        }

        rootView.findViewById<TextView>(R.id.menuNuevaMascota)?.setOnClickListener {
            menuOpciones.visibility = View.GONE
            startActivity(Intent(requireContext(), activity_nueva_mascota::class.java))
        }

        rootView.findViewById<TextView>(R.id.menuNuevoDiagnostico)?.setOnClickListener {
            menuOpciones.visibility = View.GONE
            startActivity(Intent(requireContext(), activity_nuevo_diagnostico::class.java))
        }

        rootView.findViewById<TextView>(R.id.menuAjustes)?.setOnClickListener {
            menuOpciones.visibility = View.GONE
            startActivity(Intent(requireContext(), activity_ajustes::class.java))
        }

        return rootView
    }

    private fun obtenerClientes(): List<Cliente> {
        val dbHelper = DatabaseHelper(requireContext())
        val lista = mutableListOf<Cliente>()
        return lista
    }
}
