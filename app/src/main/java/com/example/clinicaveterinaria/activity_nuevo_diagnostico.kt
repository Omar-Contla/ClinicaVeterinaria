package com.example.clinicaveterinaria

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

class activity_nuevo_diagnostico : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nuevo_diagnostico)

        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
        bottomNav?.selectedItemId = R.id.nav_diagnosticos
        bottomNav?.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, MenuPrincipal::class.java)
                    intent.putExtra("target_tab", R.id.nav_home)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_clientes -> {
                    startActivity(Intent(this, MenuPrincipal::class.java).putExtra("target_tab", R.id.nav_clientes).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    finish()
                    true
                }
                R.id.nav_mascotas -> {
                    startActivity(Intent(this, MenuPrincipal::class.java).putExtra("target_tab", R.id.nav_mascotas).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    finish()
                    true
                }
                R.id.nav_diagnosticos -> true
                R.id.nav_ajustes -> {
                    startActivity(Intent(this, MenuPrincipal::class.java).putExtra("target_tab", R.id.nav_ajustes).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    finish()
                    true
                }
                else -> false
            }
        }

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
            val activityInicio = Intent(this, MenuPrincipal::class.java)
            activityInicio.putExtra("target_tab", R.id.nav_home)
            activityInicio.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(activityInicio)
            finish()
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
            val activityAjustes = Intent(this, MenuPrincipal::class.java).putExtra("target_tab", R.id.nav_ajustes).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(activityAjustes)
        }

        guardar.setOnClickListener {
            val tipo = findViewById<EditText>(R.id.txtTipoDiagnostico)
            val sintomas = findViewById<EditText>(R.id.txtSintomas)
            val temperatura = findViewById<EditText>(R.id.txtTemperatura)
            val peso = findViewById<EditText>(R.id.txtPeso)
            val diagnostico = findViewById<EditText>(R.id.txtDiagnostico)
            val gravedad = findViewById<EditText>(R.id.txtGravedad)
            val fecha = findViewById<EditText>(R.id.txtFecha)
            val hora = findViewById<EditText>(R.id.txtHora)
            val estado = findViewById<EditText>(R.id.txtEstadoTratamiento)

            val campos = listOf(tipo, sintomas, temperatura, peso, diagnostico, gravedad, fecha, hora, estado)
            campos.forEach { it.error = null }
            val vacio = campos.firstOrNull { it.text.toString().isBlank() }
            if (vacio != null) {
                vacio.error = getString(R.string.cliente_campo_requerido)
                vacio.requestFocus()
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
                val menu = Intent(this, MenuPrincipal::class.java)
                menu.putExtra("target_tab", R.id.nav_diagnosticos)
                menu.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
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
