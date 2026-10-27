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

class activity_ajustes : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ajustes)

        val volverInicio = findViewById<TextView>(R.id.btnVolverInicio)
        volverInicio.setOnClickListener {
            val activityInicio = Intent(this, activity_inicio::class.java)
            activityInicio.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(activityInicio)
            finish()
        }


        val clientes = findViewById<ImageView>(R.id.btnClientes)
        val mascotas = findViewById<ImageView>(R.id.btnMascotas)
        val diagnosticos = findViewById<ImageView>(R.id.btnDiagnosticos)
        val logo = findViewById<ImageView>(R.id.imgLogoVeterinaria)
        val menuNuevoCliente = findViewById<TextView>(R.id.menuNuevoCliente)
        val menuOpciones = findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)
        val guardar = findViewById<Button>(R.id.btnGuardar)
        val cerrarSesion = findViewById<Button>(R.id.btnCerrarSesion)
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)

        clientes.setOnClickListener {
            val activityClientes = Intent(this, activity_clientes::class.java)
            startActivity(activityClientes)
        }

        mascotas.setOnClickListener {
            val activityMascotas = Intent(this, activity_mascotas::class.java)
            startActivity(activityMascotas)
        }

        diagnosticos.setOnClickListener {
            val activityDiagnosticos = Intent(this, activity_buscar_diagnostico::class.java)
            startActivity(activityDiagnosticos)
        }

        logo.setOnClickListener {
            val activityInicio = Intent(this, activity_inicio::class.java)
            startActivity(activityInicio)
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

        guardar.setOnClickListener {
            val activityInicio = Intent(this, activity_inicio::class.java)
            startActivity(activityInicio)
        }

        cerrarSesion.setOnClickListener {
            val activityCerrarSesion = Intent(this, activity_cerrar_sesion::class.java)
            startActivity(activityCerrarSesion)
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        menuAjustes.setOnClickListener {
            menuOpciones.visibility = View.GONE
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            val densidad = resources.displayMetrics.density
            val fondo = findViewById<View>(R.id.fondoNavegacion)
            val fondoParametros = fondo.layoutParams
            fondoParametros.height = (66 * densidad).toInt() + systemBars.bottom
            if (fondo.height != fondoParametros.height) {
                fondo.layoutParams = fondoParametros
            }
            val linea = findViewById<View>(R.id.lineaInferior)
            val lineaParametros = linea.layoutParams as ConstraintLayout.LayoutParams
            val margenInferior = (64 * densidad).toInt() + systemBars.bottom
            if (lineaParametros.bottomMargin != margenInferior) {
                lineaParametros.bottomMargin = margenInferior
                linea.layoutParams = lineaParametros
            }
            insets
        }
    }
}
