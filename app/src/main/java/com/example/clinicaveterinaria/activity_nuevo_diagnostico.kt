package com.example.clinicaveterinaria

import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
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
            estado: EditText
        ) {
            configurarLista(
                tipo,
                R.string.diagnostico_elegir_tipo,
                R.array.tipos_diagnostico,
                R.string.diagnostico_otro_tipo to R.string.diagnostico_escribir_tipo
            )
            configurarFecha(fecha)
            configurarLista(estado, R.string.diagnostico_elegir_estado, R.array.estados_tratamiento)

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

        val spnMascotaDiagnostico = findViewById<Spinner>(R.id.spnMascotaDiagnostico)
        val spnPersonalDiagnostico = findViewById<Spinner>(R.id.spnPersonalDiagnostico)

        val dbMascotas = DatabaseHelper(this)
        val listaMascotas = try {
            dbMascotas.obtenerMascotas()
        } finally {
            dbMascotas.close()
        }

        val dbPersonal = DatabaseHelper(this)
        val listaPersonal = try {
            dbPersonal.obtenerListaPersonal()
        } finally {
            dbPersonal.close()
        }

        val opcionesMascotas = mutableListOf<String>()
        if (listaMascotas.isEmpty()) {
            opcionesMascotas.add(getString(R.string.sin_mascotas_registradas))
        } else {
            opcionesMascotas.add(getString(R.string.seleccionar_mascota))
            listaMascotas.forEach { mascota ->
                opcionesMascotas.add("${mascota.id_mascota} - ${mascota.nombre} (${mascota.especie})")
            }
        }
        val adapterMascotas = ArrayAdapter(this, R.layout.item_spinner_cliente, opcionesMascotas)
        adapterMascotas.setDropDownViewResource(R.layout.item_spinner_dropdown)
        spnMascotaDiagnostico.adapter = adapterMascotas

        val opcionesPersonal = mutableListOf<String>()
        if (listaPersonal.isEmpty()) {
            opcionesPersonal.add(getString(R.string.sin_personal_registrado))
        } else {
            opcionesPersonal.add(getString(R.string.seleccionar_personal))
            listaPersonal.forEach { p ->
                opcionesPersonal.add("${p.id_personal} - ${p.nombre} ${p.apellidos}")
            }
        }
        val adapterPersonal = ArrayAdapter(this, R.layout.item_spinner_cliente, opcionesPersonal)
        adapterPersonal.setDropDownViewResource(R.layout.item_spinner_dropdown)
        spnPersonalDiagnostico.adapter = adapterPersonal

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
        configurarSelectoresDiagnostico(tipo, fecha, hora, estado)

        guardar.setOnClickListener {
            val sintomas = findViewById<EditText>(R.id.txtSintomas)
            val temperatura = findViewById<EditText>(R.id.txtTemperatura)
            val peso = findViewById<EditText>(R.id.txtPeso)
            val diagnostico = findViewById<EditText>(R.id.txtDiagnostico)
            val gravedad = findViewById<EditText>(R.id.txtGravedad)

            val campos = listOf(tipo, sintomas, temperatura, peso, diagnostico, gravedad, fecha, hora, estado)
            campos.forEach { it.error = null }
            val vacio = campos.firstOrNull { it.text.toString().isBlank() }
            if (vacio != null) {
                vacio.error = getString(R.string.cliente_campo_requerido)
                if (!vacio.requestFocus()) {
                    vacio.requestRectangleOnScreen(android.graphics.Rect(0, 0, vacio.width, vacio.height))
                }
                return@setOnClickListener
            }

            if (listaMascotas.isEmpty() || spnMascotaDiagnostico.selectedItemPosition <= 0) {
                Toast.makeText(this, R.string.error_seleccionar_mascota, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (listaPersonal.isEmpty() || spnPersonalDiagnostico.selectedItemPosition <= 0) {
                Toast.makeText(this, R.string.error_seleccionar_personal, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val mascotaSeleccionada = listaMascotas[spnMascotaDiagnostico.selectedItemPosition - 1]
            val numero_id_mascota = mascotaSeleccionada.id_mascota

            val personalSeleccionado = listaPersonal[spnPersonalDiagnostico.selectedItemPosition - 1]
            val numero_id_personal = personalSeleccionado.id_personal

            guardar.isEnabled = false
            val db = DatabaseHelper(this)
            val resultado = try {
                db.registrarDiagnostico(
                    numero_id_mascota,
                    numero_id_personal,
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
