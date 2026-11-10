package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.floatingactionbutton.FloatingActionButton

class DiagnosticoFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_diagnostico, container, false)
        view.findViewById<FloatingActionButton>(R.id.fabAgregarDiagnostico)?.setOnClickListener {
            startActivity(Intent(requireContext(), activity_nuevo_diagnostico::class.java))
        }
        return view
    }
}
