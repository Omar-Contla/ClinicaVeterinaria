package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class MascotasFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mascotas, container, false)
        view.findViewById<TextView>(R.id.btnGestionarMascotas)?.setOnClickListener {
            startActivity(Intent(requireContext(), activity_mascotas::class.java))
        }
        return view
    }
}
