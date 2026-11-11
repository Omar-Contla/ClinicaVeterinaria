package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class DiagnosticoFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_diagnostico, container, false)
        val rvDiagnosticos = view.findViewById<RecyclerView>(R.id.rvDiagnosticos)
        rvDiagnosticos.layoutManager = LinearLayoutManager(requireContext())
        rvDiagnosticos.adapter = DiagnosticosAdapter(emptyList(),
            onEditarClick = {
                startActivity(Intent(requireContext(), activity_editar_diagnostico::class.java))
            },
            onEliminarClick = {
                startActivity(Intent(requireContext(), activity_eliminar_registro::class.java))
            })
        view.findViewById<FloatingActionButton>(R.id.fabAgregarDiagnostico).setOnClickListener {
            startActivity(Intent(requireContext(), activity_nuevo_diagnostico::class.java))
        }
        return view
    }

    override fun onResume() {
        super.onResume()
        val db = DatabaseHelper(requireContext())
        try {
            val lista = view?.findViewById<RecyclerView>(R.id.rvDiagnosticos)
            val datos = db.obtenerDiagnosticos()
            (lista?.adapter as? DiagnosticosAdapter)?.actualizarLista(datos)
            view?.findViewById<View>(R.id.lblDiagnosticosVacios)?.visibility =
                if (datos.isEmpty()) View.VISIBLE else View.GONE
        } catch (e: android.database.SQLException) {
            android.widget.Toast.makeText(requireContext(), R.string.registro_error_cargar, android.widget.Toast.LENGTH_LONG).show()
        } finally {
            db.close()
        }
    }

    override fun onDestroyView() {
        view?.findViewById<RecyclerView>(R.id.rvDiagnosticos)?.adapter = null
        super.onDestroyView()
    }
}
