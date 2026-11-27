package com.example.clinicaveterinaria

import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.clinicaveterinaria.activity_nueva_mascota.Companion.asignarSeleccion
import com.example.clinicaveterinaria.activity_nueva_mascota.Companion.configurarFecha
import com.example.clinicaveterinaria.activity_nueva_mascota.Companion.configurarLista
import com.example.clinicaveterinaria.activity_nueva_mascota.Companion.prepararSelector
import java.util.Calendar
import java.util.Locale

class activity_nuevo_diagnostico : AppCompatActivity() {
    companion object {
        internal fun AppCompatActivity.configurarSelectoresDiagnostico(
            tipo: EditText,
            fecha: EditText,
            hora: EditText,
            estado: EditText,
            gravedad: EditText,
            personal: EditText
        ) {
            configurarLista(
                tipo,
                R.string.diagnostico_elegir_tipo,
                R.array.tipos_diagnostico,
                R.string.diagnostico_otro_tipo to R.string.diagnostico_escribir_tipo
            )
            configurarFecha(fecha)
            configurarLista(estado, R.string.diagnostico_elegir_estado, R.array.estados_tratamiento)
            configurarLista(gravedad, R.string.diagnostico_elegir_gravedad, R.array.niveles_gravedad)
            configurarLista(
                personal,
                R.string.personal_elegir_puesto,
                R.array.puestos_personal,
                R.string.personal_otro_puesto to R.string.personal_escribir_puesto
            )

            hora.prepararSelector()
            hora.setOnClickListener {
                val ahora = Calendar.getInstance()
                val guardada = Regex("([01]?[0-9]|2[0-3]):([0-5][0-9])(?::[0-5][0-9])?")
                    .matchEntire(hora.text.toString().trim())
                val horas = guardada?.groupValues?.get(1)?.toInt() ?: ahora.get(Calendar.HOUR_OF_DAY)
                val minutos = guardada?.groupValues?.get(2)?.toInt() ?: ahora.get(Calendar.MINUTE)
                TimePickerDialog(this, { _, horaElegida, minutoElegido ->
                    hora.asignarSeleccion(String.format(Locale.ROOT, "%02d:%02d", horaElegida, minutoElegido))
                }, horas, minutos, true).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nuevo_diagnostico)

        MenuPrincipal.configurarNavegacionFormulario(this, R.id.nav_diagnosticos)

        val logo = findViewById<ImageView>(R.id.imgLogoVeterinaria)
        val menuNuevoCliente = findViewById<TextView>(R.id.menuNuevoCliente)
        val menuOpciones = findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)
        val guardar = findViewById<Button>(R.id.btnGuardar)
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)

        val spnClienteDiagnostico = findViewById<Spinner>(R.id.spnClienteDiagnostico)
        val spnMascotaDiagnostico = findViewById<Spinner>(R.id.spnMascotaDiagnostico)

        val dbMascotas = DatabaseHelper(this)
        val listaMascotas = try {
            dbMascotas.obtenerMascotas()
        } finally {
            dbMascotas.close()
        }

        val dbClientes = DatabaseHelper(this)
        val listaClientes = try {
            dbClientes.obtenerListaClientes()
        } finally {
            dbClientes.close()
        }

        val opcionesClientes = mutableListOf<String>()
        if (listaClientes.isEmpty()) {
            opcionesClientes.add(getString(R.string.sin_clientes_registrados))
        } else {
            opcionesClientes.add(getString(R.string.seleccionar_cliente))
            listaClientes.forEach { cliente ->
                opcionesClientes.add("${cliente.id_cliente} - ${cliente.nombre} ${cliente.apellidos}")
            }
        }
        val adapterClientes = ArrayAdapter(this, R.layout.item_spinner_cliente, opcionesClientes)
        adapterClientes.setDropDownViewResource(R.layout.item_spinner_dropdown)
        spnClienteDiagnostico.adapter = adapterClientes

        var mascotasDelCliente = listaMascotas
        var clienteFiltrado = -1
        val opcionesMascotas = mutableListOf<String>()
        val adapterMascotas = ArrayAdapter(this, R.layout.item_spinner_cliente, opcionesMascotas)
        adapterMascotas.setDropDownViewResource(R.layout.item_spinner_dropdown)
        spnMascotaDiagnostico.adapter = adapterMascotas

        fun mostrarMascotasDe(idCliente: Int) {
            clienteFiltrado = idCliente
            mascotasDelCliente = if (idCliente == -1) listaMascotas else listaMascotas.filter { it.id_cliente == idCliente }
            opcionesMascotas.clear()
            if (mascotasDelCliente.isEmpty()) {
                opcionesMascotas.add(getString(R.string.sin_mascotas_registradas))
            } else {
                opcionesMascotas.add(getString(R.string.seleccionar_mascota))
                mascotasDelCliente.forEach { mascota ->
                    opcionesMascotas.add("${mascota.id_mascota} - ${mascota.nombre} (${mascota.especie})")
                }
            }
            adapterMascotas.notifyDataSetChanged()
            spnMascotaDiagnostico.setSelection(0)
        }
        mostrarMascotasDe(-1)

        spnClienteDiagnostico.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val idCliente = if (position > 0) listaClientes[position - 1].id_cliente else -1
                if (idCliente != clienteFiltrado) mostrarMascotasDe(idCliente)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        logo.setOnClickListener {
            MenuPrincipal.volverASeccion(this, R.id.nav_home)
        }

        menuNuevoCliente.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityNuevoCliente = Intent(this, activity_nuevo_cliente::class.java)
            startActivity(activityNuevoCliente)
        }

        menuNuevaMascota.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityNuevaMascota = Intent(this, activity_nueva_mascota::class.java)
            startActivity(activityNuevaMascota)
        }

        menuAjustes.setOnClickListener {
            menuOpciones.visibility = View.GONE
            MenuPrincipal.volverASeccion(this, R.id.nav_ajustes)
        }

        val tipo = findViewById<EditText>(R.id.txtTipoDiagnostico)
        val fecha = findViewById<EditText>(R.id.txtFecha)
        val hora = findViewById<EditText>(R.id.txtHora)
        val estado = findViewById<EditText>(R.id.txtEstadoTratamiento)
        val gravedad = findViewById<EditText>(R.id.txtGravedad)
        val personal = findViewById<EditText>(R.id.txtPersonalDiagnostico)
        configurarSelectoresDiagnostico(tipo, fecha, hora, estado, gravedad, personal)

        guardar.setOnClickListener {
            val sintomas = findViewById<EditText>(R.id.txtSintomas)
            val temperatura = findViewById<EditText>(R.id.txtTemperatura)
            val peso = findViewById<EditText>(R.id.txtPeso)
            val diagnostico = findViewById<EditText>(R.id.txtDiagnostico)

            val campos = listOf(personal, tipo, sintomas, temperatura, peso, diagnostico, gravedad, fecha, hora, estado)
            campos.forEach { it.error = null }
            val vacio = campos.firstOrNull { it.text.toString().isBlank() }
            if (vacio != null) {
                vacio.error = getString(R.string.cliente_campo_requerido)
                if (!vacio.requestFocus()) {
                    vacio.requestRectangleOnScreen(android.graphics.Rect(0, 0, vacio.width, vacio.height))
                }
                return@setOnClickListener
            }

            if (listaClientes.isEmpty() || spnClienteDiagnostico.selectedItemPosition <= 0) {
                Toast.makeText(this, R.string.error_seleccionar_cliente, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (mascotasDelCliente.isEmpty() || spnMascotaDiagnostico.selectedItemPosition <= 0) {
                Toast.makeText(this, R.string.error_seleccionar_mascota, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val mascotaSeleccionada = mascotasDelCliente[spnMascotaDiagnostico.selectedItemPosition - 1]
            val numero_id_mascota = mascotaSeleccionada.id_mascota

            guardar.isEnabled = false
            val db = DatabaseHelper(this)
            val resultado = try {
                db.registrarDiagnostico(
                    numero_id_mascota,
                    personal.text.toString().trim(),
                    tipo.text.toString().trim(),
                    sintomas.text.toString().trim(),
                    temperatura.text.toString().trim(),
                    peso.text.toString().trim(),
                    diagnostico.text.toString().trim(),
                    gravedad.text.toString().trim(),
                    fecha.text.toString().trim(),
                    hora.text.toString().trim(),
                    estado.text.toString().trim()
                )
            } finally {
                db.close()
            }
            if (resultado > 0) {
                Toast.makeText(this, R.string.registro_guardado, Toast.LENGTH_SHORT).show()
                val menu = MenuPrincipal.intentSeccion(this, R.id.nav_diagnosticos)
                    .putExtra(DiagnosticoFragment.MOSTRAR_TODOS, true)
                startActivity(menu)
                finish()
            } else {
                guardar.isEnabled = true
                Toast.makeText(this, R.string.registro_error_diagnostico, Toast.LENGTH_LONG).show()
            }
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        menuNuevoDiagnostico.setOnClickListener {
            menuOpciones.visibility = View.GONE
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
    }
}
