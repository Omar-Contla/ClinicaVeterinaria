package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class activity_buscar_diagnostico : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_buscar_diagnostico)

        val volverInicio = findViewById<TextView>(R.id.btnVolverInicio)
        volverInicio.setOnClickListener {
            val activityInicio = Intent(this, MenuPrincipal::class.java)
            activityInicio.putExtra("target_tab", R.id.nav_home)
            activityInicio.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(activityInicio)
            finish()
        }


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

        findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAgregarDiagnostico)?.setOnClickListener {
            val activityNuevoDiagnostico = Intent(this, activity_nuevo_diagnostico::class.java)
            startActivity(activityNuevoDiagnostico)
        }



        val logo = findViewById<ImageView>(R.id.imgLogoVeterinaria)
        val menuNuevoCliente = findViewById<TextView>(R.id.menuNuevoCliente)
        val menuOpciones = findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)
        val buscar = findViewById<Button>(R.id.btnBuscarDiagnostico)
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
            val activityAjustes = Intent(this, MenuPrincipal::class.java).putExtra("target_tab", R.id.nav_ajustes).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(activityAjustes)
        }

        buscar.setOnClickListener {
            val activityDiagnosticos = Intent(this, MenuPrincipal::class.java).putExtra("target_tab", R.id.nav_diagnosticos).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(activityDiagnosticos)
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
    }
}

