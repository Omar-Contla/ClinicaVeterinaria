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
            val activityInicio = Intent(this, activity_inicio::class.java)
            activityInicio.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(activityInicio)
            finish()
        }



        val clientes = findViewById<ImageView>(R.id.btnClientes)
        val diagnosticos = findViewById<ImageView>(R.id.btnDiagnosticos)
        val ajustes = findViewById<ImageView>(R.id.btnAjustes)
        val logo = findViewById<ImageView>(R.id.imgLogoVeterinaria)
        val menuNuevoCliente = findViewById<TextView>(R.id.menuNuevoCliente)
        val menuOpciones = findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)
        val editar1 = findViewById<ImageView>(R.id.btnEditar1)
        val eliminar1 = findViewById<ImageView>(R.id.btnEliminar1)
        val tarjeta1 = findViewById<ConstraintLayout>(R.id.tarjeta1)
        val editar2 = findViewById<ImageView>(R.id.btnEditar2)
        val eliminar2 = findViewById<ImageView>(R.id.btnEliminar2)
        val tarjeta2 = findViewById<ConstraintLayout>(R.id.tarjeta2)
        val editar3 = findViewById<ImageView>(R.id.btnEditar3)
        val eliminar3 = findViewById<ImageView>(R.id.btnEliminar3)
        val tarjeta3 = findViewById<ConstraintLayout>(R.id.tarjeta3)
        val editar4 = findViewById<ImageView>(R.id.btnEditar4)
        val eliminar4 = findViewById<ImageView>(R.id.btnEliminar4)
        val tarjeta4 = findViewById<ConstraintLayout>(R.id.tarjeta4)
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)

        clientes.setOnClickListener {
            val activityClientes = Intent(this, activity_clientes::class.java)
            startActivity(activityClientes)
        }

        diagnosticos.setOnClickListener {
            val activityDiagnosticos = Intent(this, activity_buscar_diagnostico::class.java)
            startActivity(activityDiagnosticos)
        }

        ajustes.setOnClickListener {
            val activityAjustes = Intent(this, activity_ajustes::class.java)
            startActivity(activityAjustes)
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

        menuAjustes.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityAjustes = Intent(this, activity_ajustes::class.java)
            startActivity(activityAjustes)
        }

        editar1.setOnClickListener {
            val activityEditar = Intent(this, activity_editar_mascota::class.java)
            startActivity(activityEditar)
        }

        eliminar1.setOnClickListener {
            val activityEliminarRegistro = Intent(this, activity_eliminar_registro::class.java)
            startActivity(activityEliminarRegistro)
        }

        tarjeta1.setOnClickListener {
            val activityDiagnosticos = Intent(this, activity_buscar_diagnostico::class.java)
            startActivity(activityDiagnosticos)
        }

        editar2.setOnClickListener {
            val activityEditar = Intent(this, activity_editar_mascota::class.java)
            startActivity(activityEditar)
        }

        eliminar2.setOnClickListener {
            val activityEliminarRegistro = Intent(this, activity_eliminar_registro::class.java)
            startActivity(activityEliminarRegistro)
        }

        tarjeta2.setOnClickListener {
            val activityDiagnosticos = Intent(this, activity_buscar_diagnostico::class.java)
            startActivity(activityDiagnosticos)
        }

        editar3.setOnClickListener {
            val activityEditar = Intent(this, activity_editar_mascota::class.java)
            startActivity(activityEditar)
        }

        eliminar3.setOnClickListener {
            val activityEliminarRegistro = Intent(this, activity_eliminar_registro::class.java)
            startActivity(activityEliminarRegistro)
        }

        tarjeta3.setOnClickListener {
            val activityDiagnosticos = Intent(this, activity_buscar_diagnostico::class.java)
            startActivity(activityDiagnosticos)
        }

        editar4.setOnClickListener {
            val activityEditar = Intent(this, activity_editar_mascota::class.java)
            startActivity(activityEditar)
        }

        eliminar4.setOnClickListener {
            val activityEliminarRegistro = Intent(this, activity_eliminar_registro::class.java)
            startActivity(activityEliminarRegistro)
        }

        tarjeta4.setOnClickListener {
            val activityDiagnosticos = Intent(this, activity_buscar_diagnostico::class.java)
            startActivity(activityDiagnosticos)
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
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
