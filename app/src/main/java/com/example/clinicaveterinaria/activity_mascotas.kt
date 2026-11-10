package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class activity_mascotas : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mascotas)

        val volverInicio = findViewById<TextView>(R.id.btnVolverInicio)
        volverInicio.setOnClickListener {
            val activityInicio = Intent(this, MenuPrincipal::class.java)
            activityInicio.putExtra("target_tab", R.id.nav_home)
            activityInicio.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(activityInicio)
            finish()
        }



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
                    startActivity(Intent(this, activity_clientes::class.java))
                    finish()
                    true
                }
                R.id.nav_mascotas -> true
                R.id.nav_diagnosticos -> {
                    startActivity(Intent(this, activity_buscar_diagnostico::class.java))
                    finish()
                    true
                }
                R.id.nav_ajustes -> {
                    startActivity(Intent(this, activity_ajustes::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }

        findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAgregarMascota)?.setOnClickListener {
            val activityNuevaMascota = Intent(this, activity_nueva_mascota::class.java)
            startActivity(activityNuevaMascota)
        }
        val logo = findViewById<ImageView>(R.id.imgLogoVeterinaria)
        val menuNuevoCliente = findViewById<TextView>(R.id.menuNuevoCliente)
        val menuOpciones = findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)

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

        menuNuevoDiagnostico.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityNuevoDiagnostico = Intent(this, activity_nuevo_diagnostico::class.java)
            startActivity(activityNuevoDiagnostico)
        }

        menuAjustes.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityAjustes = Intent(this, activity_ajustes::class.java)
            startActivity(activityAjustes)
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        val lista = findViewById<android.widget.LinearLayout>(R.id.listaMascotas)
        lista.removeAllViews()
        val mascotasData = listOf(
            listOf("Manchas", "canino", "labrador", "23/12/24", "Blanco con manchas negras", "2"),
            listOf("Luna", "felino", "siames", "10/05/23", "Gris", "3"),
            listOf("Rocky", "canino", "pastor aleman", "15/01/22", "Negro y cafe", "4"),
            listOf("Milo", "canino", "poodle", "05/08/25", "Blanco", "5")
        )
        for (m in mascotasData) {
            val tarjeta = layoutInflater.inflate(R.layout.item_mascota, lista, false)
            tarjeta.findViewById<TextView>(R.id.txtNombreMascota)?.text = m[0]
            tarjeta.findViewById<TextView>(R.id.txtEspecie)?.text = "Especie: ${m[1]}"
            tarjeta.findViewById<TextView>(R.id.txtRaza)?.text = "Raza: ${m[2]}"
            tarjeta.findViewById<TextView>(R.id.txtFechaNacimiento)?.text = "Fecha de nacimiento: ${m[3]}"
            tarjeta.findViewById<TextView>(R.id.txtColor)?.text = "Color: ${m[4]}"
            tarjeta.findViewById<TextView>(R.id.txtChip)?.text = "Chip: ${m[5]}"
            tarjeta.findViewById<android.widget.Button>(R.id.btnEditar)?.setOnClickListener {
                startActivity(Intent(this, activity_editar_mascota::class.java))
            }
            tarjeta.findViewById<android.widget.Button>(R.id.btnEliminar)?.setOnClickListener {
                startActivity(Intent(this, activity_eliminar_registro::class.java))
            }
            tarjeta.setOnClickListener {
                startActivity(Intent(this, activity_buscar_diagnostico::class.java))
            }
            lista.addView(tarjeta)
        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
    }
}

