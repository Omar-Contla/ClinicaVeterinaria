package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class DiagnosticoFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_diagnostico, container, false)
        view.findViewById<TextView>(R.id.btnGestionarDiagnosticos)?.setOnClickListener {
            startActivity(Intent(requireContext(), activity_buscar_diagnostico::class.java))
        }
        return view
    }
}
