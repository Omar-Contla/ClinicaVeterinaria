package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class ClientesFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_clientes, container, false)
        view.findViewById<TextView>(R.id.btnGestionarClientes)?.setOnClickListener {
            startActivity(Intent(requireContext(), activity_clientes::class.java))
        }
        return view
    }
}
