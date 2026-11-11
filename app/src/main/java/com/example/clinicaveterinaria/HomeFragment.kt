package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        view.findViewById<View>(R.id.btnAbrirClientes)?.setOnClickListener {
            (activity as? MenuPrincipal)?.selectTab(R.id.nav_clientes)
                ?: startActivity(Intent(requireContext(), MenuPrincipal::class.java).putExtra("target_tab", R.id.nav_clientes).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        }

        view.findViewById<View>(R.id.btnAbrirMascotas)?.setOnClickListener {
            (activity as? MenuPrincipal)?.selectTab(R.id.nav_mascotas)
                ?: startActivity(Intent(requireContext(), MenuPrincipal::class.java).putExtra("target_tab", R.id.nav_mascotas).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        }

        view.findViewById<View>(R.id.btnAbrirDiagnosticos)?.setOnClickListener {
            (activity as? MenuPrincipal)?.selectTab(R.id.nav_diagnosticos)
        }

        val resumen = view.findViewById<TextView>(R.id.lblResumenClientes)
        if (resumen != null) {
            val db = DatabaseHelper(requireContext())
            try {
                val total = db.contarClientes()
                resumen.text = if (total == 0L) getString(R.string.inicio_sin_clientes)
                else getString(R.string.inicio_total_clientes, total)
            } catch (_: android.database.SQLException) {
                resumen.setText(R.string.inicio_error_clientes)
            } finally {
                db.close()
            }
        }

        return view
    }
}
