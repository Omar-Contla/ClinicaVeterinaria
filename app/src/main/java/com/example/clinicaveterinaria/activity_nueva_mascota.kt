package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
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
            val id_cliente = findViewById<EditText>(R.id.txtClienteMascota)
            val nombre = findViewById<EditText>(R.id.txtNombreMascota)
            val especie = findViewById<EditText>(R.id.txtEspecie)
            val raza = findViewById<EditText>(R.id.txtRaza)
            val fecha_nacimiento = findViewById<EditText>(R.id.txtFechaNacimiento)
            val sexo = findViewById<EditText>(R.id.txtSexo)
            val color = findViewById<EditText>(R.id.txtColor)
            val chip = findViewById<EditText>(R.id.txtChip)
            val esterilizado = findViewById<EditText>(R.id.txtEsterilizado)
            val campos = listOf(id_cliente, nombre, especie, raza, fecha_nacimiento, sexo, color, chip, esterilizado)
            campos.forEach { it.error = null }
            val vacio = campos.firstOrNull { it.text.toString().isBlank() }
            if (vacio != null) {
                vacio.error = getString(R.string.cliente_campo_requerido)
                vacio.requestFocus()
                return@setOnClickListener
            }
            val numero_id_cliente = id_cliente.text.toString().trim().toIntOrNull()
            if (numero_id_cliente == null || numero_id_cliente <= 0) {
                id_cliente.error = getString(R.string.registro_id_valido)
                id_cliente.requestFocus()
                return@setOnClickListener
            }
            guardar.isEnabled = false
            val db = DatabaseHelper(this)
            val resultado = try {
                db.registrarMascota(numero_id_cliente, nombre.text.toString().trim(), especie.text.toString().trim(), raza.text.toString().trim(), fecha_nacimiento.text.toString().trim(), sexo.text.toString().trim(), color.text.toString().trim(), chip.text.toString().trim(), esterilizado.text.toString().trim())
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
