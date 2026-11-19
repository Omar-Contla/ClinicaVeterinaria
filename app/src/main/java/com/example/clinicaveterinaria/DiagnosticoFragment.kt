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
            onEditarClick = { diagnostico ->
                val intent = Intent(requireContext(), activity_editar_diagnostico::class.java).apply {
                    putExtra("id_diagnostico", diagnostico.id_diagnostico)
                    putExtra("id_mascota", diagnostico.id_mascota)
                    putExtra("id_personal", diagnostico.id_personal)
                    putExtra("tipo", diagnostico.tipo)
                    putExtra("sintomas", diagnostico.sintomas)
                    putExtra("temperatura", diagnostico.temperatura)
                    putExtra("peso", diagnostico.peso)
                    putExtra("diagnostico", diagnostico.diagnostico)
                    putExtra("gravedad", diagnostico.gravedad)
                    putExtra("fecha", diagnostico.fecha)
                    putExtra("hora", diagnostico.hora)
                    putExtra("estado", diagnostico.estado)
                }
                startActivity(intent)
            },
            onEliminarClick = { diagnostico ->
                startActivity(Intent(requireContext(), activity_eliminar_registro::class.java).apply {
                    putExtra(activity_eliminar_registro.EXTRA_TIPO, activity_eliminar_registro.TIPO_DIAGNOSTICO)
                    putExtra(activity_eliminar_registro.EXTRA_ID, diagnostico.id_diagnostico.toLong())
                    putExtra(activity_eliminar_registro.EXTRA_NOMBRE, diagnostico.tipo)
                })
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
