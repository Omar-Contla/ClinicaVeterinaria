package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MascotasFragment : Fragment() {
    private lateinit var rvMascotas: RecyclerView
    private lateinit var mascotaAdapter: MascotasAdapter
    private lateinit var buscar: EditText
    private lateinit var menuOpciones: ConstraintLayout

    private var mascotasData: List<Mascota> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mascotas, container, false)

        rvMascotas = view.findViewById(R.id.rvMascotas)
        rvMascotas.layoutManager = LinearLayoutManager(requireContext())
        mascotaAdapter = MascotasAdapter(mascotasData,
            onEditarClick = { mascota ->
                val intent = Intent(requireContext(), activity_editar_mascota::class.java).apply {
                    putExtra("id_mascota", mascota.id_mascota)
                    putExtra("id_cliente", mascota.id_cliente)
                    putExtra("nombre", mascota.nombre)
                    putExtra("especie", mascota.especie)
                    putExtra("raza", mascota.raza)
                    putExtra("fecha_nacimiento", mascota.fecha_nacimiento)
                    putExtra("sexo", mascota.sexo)
                    putExtra("color", mascota.color)
                    putExtra("chip", mascota.chip)
                    putExtra("esterilizado", mascota.esterilizado)
                }
                startActivity(intent)
            },
            onEliminarClick = { mascota ->
                startActivity(Intent(requireContext(), activity_eliminar_registro::class.java).apply {
                    putExtra(activity_eliminar_registro.EXTRA_TIPO, activity_eliminar_registro.TIPO_MASCOTA)
                    putExtra(activity_eliminar_registro.EXTRA_ID, mascota.id_mascota.toLong())
                    putExtra(activity_eliminar_registro.EXTRA_NOMBRE, mascota.nombre)
                })
            },
            onItemClick = {
                (requireActivity() as MenuPrincipal).selectTab(R.id.nav_diagnosticos)
            })
        rvMascotas.adapter = mascotaAdapter
        buscar = view.findViewById(R.id.txtBuscar)
        menuOpciones = view.findViewById(R.id.menuOpciones)

        view.findViewById<FloatingActionButton>(R.id.fabAgregarMascota)?.setOnClickListener {
            startActivity(Intent(requireContext(), activity_nueva_mascota::class.java))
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
            startActivity(Intent(requireContext(), MenuPrincipal::class.java).putExtra("target_tab", R.id.nav_ajustes).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        }

        buscar.doAfterTextChanged { cargarMascotas() }

        cargarMascotas()
        return view
    }

    private fun cargarMascotas() {
        val texto = buscar.text.toString().trim()
        val filtradas = mascotasData.filter {
            texto.isEmpty() || it.id_mascota.toString() == texto ||
                it.nombre.contains(texto, true) || it.especie.contains(texto, true) ||
                it.raza.contains(texto, true) || it.color.contains(texto, true)
        }
        mascotaAdapter.actualizarLista(filtradas)
        val hayRegistros = mascotasData.isNotEmpty()
        if (!hayRegistros && buscar.text.isNotEmpty()) buscar.setText("")
        buscar.visibility = if (hayRegistros) View.VISIBLE else View.GONE
        view?.findViewById<View>(R.id.imgBuscar)?.visibility = buscar.visibility
        view?.findViewById<TextView>(R.id.lblMascotasVacias)?.apply {
            visibility = if (filtradas.isEmpty()) View.VISIBLE else View.GONE
            setText(if (mascotasData.isEmpty()) R.string.mascotas_sin_registros else R.string.mascotas_sin_coincidencias)
        }
    }

    override fun onResume() {
        super.onResume()
        val db = DatabaseHelper(requireContext())
        try {
            mascotasData = db.obtenerMascotas()
            cargarMascotas()
        } catch (e: android.database.SQLException) {
            android.widget.Toast.makeText(requireContext(), R.string.registro_error_cargar, android.widget.Toast.LENGTH_LONG).show()
        } finally {
            db.close()
        }
    }

    override fun onDestroyView() {
        rvMascotas.adapter = null
        super.onDestroyView()
    }
}
