package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class activity_nueva_mascota : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nueva_mascota)

        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
        bottomNav?.selectedItemId = R.id.nav_mascotas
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
                R.id.nav_diagnosticos -> {
                    startActivity(Intent(this, activity_buscar_diagnostico::class.java))
                    finish()
                    true
                }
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
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)
        val guardar = findViewById<Button>(R.id.btnGuardar)
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)

        val spnClienteMascota = findViewById<Spinner>(R.id.spnClienteMascota)
        val rbMacho = findViewById<RadioButton>(R.id.rbMacho)
        val rbEsterilizadoSi = findViewById<RadioButton>(R.id.rbEsterilizadoSi)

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

        val adapterSpinner = ArrayAdapter(this, R.layout.item_spinner_cliente, opcionesClientes)
        adapterSpinner.setDropDownViewResource(R.layout.item_spinner_dropdown)
        spnClienteMascota.adapter = adapterSpinner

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

        menuNuevoDiagnostico.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityNuevoDiagnostico = Intent(this, activity_nuevo_diagnostico::class.java)
            startActivity(activityNuevoDiagnostico)
        }

        menuAjustes.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityAjustes = Intent(this, MenuPrincipal::class.java).putExtra("target_tab", R.id.nav_ajustes).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(activityAjustes)
        }

        guardar.setOnClickListener {
            val nombre = findViewById<EditText>(R.id.txtNombreMascota)
            val especie = findViewById<EditText>(R.id.txtEspecie)
            val raza = findViewById<EditText>(R.id.txtRaza)
            val fecha_nacimiento = findViewById<EditText>(R.id.txtFechaNacimiento)
            val color = findViewById<EditText>(R.id.txtColor)
            val chip = findViewById<EditText>(R.id.txtChip)

            val campos = listOf(nombre, especie, raza, fecha_nacimiento, color, chip)
            campos.forEach { it.error = null }
            val vacio = campos.firstOrNull { it.text.toString().isBlank() }
            if (vacio != null) {
                vacio.error = getString(R.string.cliente_campo_requerido)
                vacio.requestFocus()
                return@setOnClickListener
            }

            if (listaClientes.isEmpty() || spnClienteMascota.selectedItemPosition <= 0) {
                Toast.makeText(this, R.string.error_seleccionar_cliente, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val clienteSeleccionado = listaClientes[spnClienteMascota.selectedItemPosition - 1]
            val numero_id_cliente = clienteSeleccionado.id_cliente

            val sexo = if (rbMacho.isChecked) "Macho" else "Hembra"
            val esterilizado = if (rbEsterilizadoSi.isChecked) "Sí" else "No"

            guardar.isEnabled = false
            val db = DatabaseHelper(this)
            val resultado = try {
                db.registrarMascota(
                    numero_id_cliente,
                    nombre.text.toString().trim(),
                    especie.text.toString().trim(),
                    raza.text.toString().trim(),
                    fecha_nacimiento.text.toString().trim(),
                    sexo,
                    color.text.toString().trim(),
                    chip.text.toString().trim(),
                    esterilizado
                )
            } finally {
                db.close()
            }
            if (resultado > 0) {
                Toast.makeText(this, R.string.registro_guardado, Toast.LENGTH_SHORT).show()
                val menu = Intent(this, MenuPrincipal::class.java)
                menu.putExtra("target_tab", R.id.nav_mascotas)
                menu.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(menu)
                finish()
            } else {
                guardar.isEnabled = true
                Toast.makeText(this, R.string.registro_error_mascota, Toast.LENGTH_LONG).show()
            }
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        menuNuevaMascota.setOnClickListener {
            menuOpciones.visibility = View.GONE
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
    }
}
