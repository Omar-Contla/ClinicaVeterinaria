package com.example.clinicaveterinaria

import android.content.Context
import android.content.res.ColorStateList
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        view.findViewById<View>(R.id.cardContadorClientes).setOnClickListener { abrirSeccion(R.id.nav_clientes) }
        view.findViewById<View>(R.id.cardContadorMascotas).setOnClickListener { abrirSeccion(R.id.nav_mascotas) }
        view.findViewById<View>(R.id.cardContadorDiagnosticos).setOnClickListener { abrirSeccion(R.id.nav_diagnosticos) }
        view.findViewById<View>(R.id.cardPendientes).setOnClickListener { abrirSeccion(R.id.nav_diagnosticos) }
        view.findViewById<View>(R.id.lblVerTodosInicio).setOnClickListener { abrirSeccion(R.id.nav_diagnosticos) }

        val consejos = resources.getStringArray(R.array.inicio_consejos)
        val dia = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        view.findViewById<TextView>(R.id.lblConsejoInicio).text = consejos[dia % consejos.size]

        val fecha = SimpleDateFormat("EEEE d 'de' MMMM", Locale("es", "MX")).format(Date())
        view.findViewById<TextView>(R.id.lblFechaInicio).text =
            fecha.replaceFirstChar { it.titlecase(Locale("es", "MX")) }

        return view
    }

    override fun onResume() {
        super.onResume()
        val view = view ?: return
        val saludo = view.findViewById<TextView>(R.id.lblSaludoInicio)
        val totalClientes = view.findViewById<TextView>(R.id.lblTotalClientes)
        val totalMascotas = view.findViewById<TextView>(R.id.lblTotalMascotas)
        val totalDiagnosticos = view.findViewById<TextView>(R.id.lblTotalDiagnosticos)
        val pendientes = view.findViewById<TextView>(R.id.lblPendientesInicio)

        val sesion = requireContext().getSharedPreferences("sesion_clinica", Context.MODE_PRIVATE)
        val db = DatabaseHelper(requireContext())
        try {
            val personal = db.obtenerPersonal(db.resolverIdPersonalDeSesion(sesion.getInt("id_personal", -1)))
            saludo.text = if (personal != null && personal.nombre.isNotBlank()) {
                getString(R.string.inicio_saludo, personal.nombre)
            } else {
                getString(R.string.inicio_saludo_generico)
            }

            totalClientes.text = db.contarClientes().toString()
            totalMascotas.text = db.contarMascotas().toString()
            totalDiagnosticos.text = db.contarDiagnosticos().toString()

            val activos = db.contarDiagnosticosPendientes().toInt()
            pendientes.text = if (activos == 0) {
                getString(R.string.inicio_pendientes_ninguno)
            } else {
                resources.getQuantityString(R.plurals.inicio_pendientes_total, activos, activos)
            }

            mostrarRecientes(view, db)
        } catch (_: android.database.SQLException) {
            pendientes.setText(R.string.inicio_error_clientes)
        } finally {
            db.close()
        }
    }

    private fun mostrarRecientes(view: View, db: DatabaseHelper) {
        val contenedor = view.findViewById<LinearLayout>(R.id.contenedorRecientes)
        val vacio = view.findViewById<TextView>(R.id.lblSinRecientes)
        val recientes = db.obtenerDiagnosticos().take(3)
        val nombres = db.obtenerMascotas().associate { it.id_mascota to it.nombre }
        val colores = intArrayOf(0xFF12A58B.toInt(), 0xFFF2A541.toInt(), 0xFF1C8FB0.toInt(), 0xFF8E6CC9.toInt())

        contenedor.removeAllViews()
        vacio.visibility = if (recientes.isEmpty()) View.VISIBLE else View.GONE

        recientes.forEach { diagnostico ->
            val item = layoutInflater.inflate(R.layout.item_inicio_reciente, contenedor, false)
            val nombre = nombres[diagnostico.id_mascota]
                ?: getString(R.string.inicio_mascota_desconocida, diagnostico.id_mascota)

            item.findViewById<TextView>(R.id.lblInicialMascota).apply {
                text = nombre.trim().take(1).uppercase()
                backgroundTintList = ColorStateList.valueOf(colores[diagnostico.id_mascota % colores.size])
            }
            item.findViewById<TextView>(R.id.lblNombreReciente).text = nombre
            item.findViewById<TextView>(R.id.lblDetalleReciente).text = "${diagnostico.tipo} · ${diagnostico.fecha}"
            item.findViewById<TextView>(R.id.lblEstadoReciente).text = diagnostico.estado
            item.findViewById<TextView>(R.id.lblGravedadReciente).apply {
                text = diagnostico.gravedad
                backgroundTintList = ColorStateList.valueOf(colorGravedad(diagnostico.gravedad))
            }
            item.setOnClickListener { abrirSeccion(R.id.nav_diagnosticos) }
            contenedor.addView(item)
        }
    }

    private fun colorGravedad(gravedad: String): Int = when (gravedad.trim().lowercase()) {
        "leve" -> 0xFF2EAF6F.toInt()
        "moderada" -> 0xFFF2A541.toInt()
        "grave" -> 0xFFE8743B.toInt()
        "crítica", "critica" -> 0xFFD64545.toInt()
        else -> 0xFF7A8F8C.toInt()
    }

    private fun abrirSeccion(seccion: Int) {
        (activity as? MenuPrincipal)?.selectTab(seccion)
            ?: startActivity(
                Intent(requireContext(), MenuPrincipal::class.java)
                    .putExtra("target_tab", seccion)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            )
    }
}
