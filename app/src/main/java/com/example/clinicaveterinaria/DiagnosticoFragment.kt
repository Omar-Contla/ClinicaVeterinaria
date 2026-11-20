package com.example.clinicaveterinaria

import android.content.Intent
import android.database.SQLException
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DiagnosticoFragment : Fragment(R.layout.fragment_diagnostico) {
    companion object {
        const val MOSTRAR_TODOS = "mostrar_todos_diagnosticos"
        private const val CONSULTA_GUARDADA = "consulta_diagnosticos"
    }

    private var consulta: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        consulta = savedInstanceState?.getString(CONSULTA_GUARDADA) ?: consulta
        val buscar = view.findViewById<EditText>(R.id.txtBuscar)
        val menu = view.findViewById<View>(R.id.menuOpciones)
        val lista = view.findViewById<RecyclerView>(R.id.rvDiagnosticos)
        lista.layoutManager = LinearLayoutManager(requireContext())
        lista.adapter = DiagnosticosAdapter(
            emptyList(),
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

        view.findViewById<View>(R.id.imgLogoVeterinaria).setOnClickListener {
            (requireActivity() as MenuPrincipal).selectTab(R.id.nav_home)
        }
        view.findViewById<View>(R.id.btnMenu).setOnClickListener { menu.isVisible = !menu.isVisible }
        view.findViewById<View>(R.id.menuAjustes).setOnClickListener {
            menu.isVisible = false
            (requireActivity() as MenuPrincipal).selectTab(R.id.nav_ajustes)
        }
        mapOf(
            R.id.menuNuevoCliente to activity_nuevo_cliente::class.java,
            R.id.menuNuevaMascota to activity_nueva_mascota::class.java,
            R.id.menuNuevoDiagnostico to activity_nuevo_diagnostico::class.java,
            R.id.fabAgregarDiagnostico to activity_nuevo_diagnostico::class.java
        ).forEach { (boton, destino) ->
            view.findViewById<View>(boton).setOnClickListener {
                menu.isVisible = false
                startActivity(Intent(requireContext(), destino))
            }
        }

        val botonBuscar = view.findViewById<View>(R.id.btnBuscarDiagnostico)
        botonBuscar.setOnClickListener {
            menu.isVisible = false
            WindowCompat.getInsetsController(requireActivity().window, buscar).hide(WindowInsetsCompat.Type.ime())
            buscar.clearFocus()
            buscarDiagnosticos(buscar.text.toString().trim())
        }
        buscar.setOnEditorActionListener { _, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_SEARCH) botonBuscar.performClick() else false
        }

        parentFragmentManager.setFragmentResultListener(MOSTRAR_TODOS, viewLifecycleOwner) { _, _ ->
            buscar.setText("")
            buscarDiagnosticos("")
        }
    }

    override fun onResume() {
        super.onResume()
        buscarDiagnosticos(consulta, volverAlInicio = false)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(CONSULTA_GUARDADA, consulta)
    }

    private fun buscarDiagnosticos(texto: String?, volverAlInicio: Boolean = true) {
        val pantalla = requireView()
        val lista = pantalla.findViewById<RecyclerView>(R.id.rvDiagnosticos)
        val mensaje = pantalla.findViewById<TextView>(R.id.lblDiagnosticosVacios)
        try {
            val (hayRegistros, coincidencias) = DatabaseHelper(requireContext()).use { db ->
                val datos = db.obtenerDiagnosticos()
                val mascotas = if (!texto.isNullOrEmpty() && datos.isNotEmpty()) {
                    db.obtenerMascotas().associate { it.id_mascota to it.nombre }
                } else {
                    emptyMap()
                }
                val filtrados = when {
                    texto == null -> emptyList()
                    texto.isEmpty() -> datos
                    else -> datos.filter { registro ->
                        registro.id_diagnostico.toString() == texto ||
                            registro.tipo.contains(texto, ignoreCase = true) ||
                            registro.diagnostico.contains(texto, ignoreCase = true) ||
                            registro.estado.contains(texto, ignoreCase = true) ||
                            mascotas[registro.id_mascota]?.contains(texto, ignoreCase = true) == true
                    }
                }
                datos.isNotEmpty() to filtrados
            }
            consulta = texto
            (lista.adapter as DiagnosticosAdapter).actualizarLista(coincidencias)
            if (volverAlInicio) lista.scrollToPosition(0)
            mensaje.setText(when {
                !hayRegistros -> R.string.diagnosticos_sin_registros
                texto == null -> R.string.buscar_diagnostico_indicacion
                else -> R.string.diagnosticos_sin_coincidencias
            })
            mensaje.isVisible = coincidencias.isEmpty()
        } catch (_: SQLException) {
            Toast.makeText(requireContext(), R.string.registro_error_cargar, Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        requireView().findViewById<RecyclerView>(R.id.rvDiagnosticos).adapter = null
        super.onDestroyView()
    }
}
