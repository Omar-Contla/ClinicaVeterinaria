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

class activity_diagnosticos : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_diagnosticos)

        val diagnosticos = findViewById<ImageView>(R.id.btnDiagnosticos)
        val clientes = findViewById<ImageView>(R.id.btnClientes)
        val mascotas = findViewById<ImageView>(R.id.btnMascotas)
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
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)

        diagnosticos.setOnClickListener {
            val activityBuscarDiagnostico = Intent(this, activity_buscar_diagnostico::class.java)
            startActivity(activityBuscarDiagnostico)
        }

        clientes.setOnClickListener {
            val activityClientes = Intent(this, activity_buscar_cliente::class.java)
            startActivity(activityClientes)
        }

        mascotas.setOnClickListener {
            val activityMascotas = Intent(this, activity_buscar_mascota::class.java)
            startActivity(activityMascotas)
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
            val activityEditar = Intent(this, activity_editar_diagnostico::class.java)
            activityEditar.putExtra("txtTipoDiagnostico", "Presuntivo")
            activityEditar.putExtra("txtSintomas", "Pequeños ácaros en las eses")
            activityEditar.putExtra("txtTemperatura", "25")
            activityEditar.putExtra("txtPeso", "2.6")
            activityEditar.putExtra("txtDiagnostico", "Paracitos")
            activityEditar.putExtra("txtGravedad", "Leve")
            activityEditar.putExtra("txtFecha", "2026-08-12")
            startActivity(activityEditar)
        }

        eliminar1.setOnClickListener {
            val activityEliminarRegistro = Intent(this, activity_eliminar_registro::class.java)
            startActivity(activityEliminarRegistro)
        }

        tarjeta1.setOnClickListener {
            val activityDiagnosticosVacio = Intent(this, activity_diagnosticos_vacio::class.java)
            startActivity(activityDiagnosticosVacio)
        }

        editar2.setOnClickListener {
            val activityEditar = Intent(this, activity_editar_diagnostico::class.java)
            activityEditar.putExtra("txtTipoDiagnostico", "Presuntivo")
            activityEditar.putExtra("txtSintomas", "Pequeños ácaros en las eses")
            activityEditar.putExtra("txtTemperatura", "25")
            activityEditar.putExtra("txtPeso", "2.6")
            activityEditar.putExtra("txtDiagnostico", "Paracitos")
            activityEditar.putExtra("txtGravedad", "Leve")
            activityEditar.putExtra("txtFecha", "2026-08-12")
            startActivity(activityEditar)
        }

        eliminar2.setOnClickListener {
            val activityEliminarRegistro = Intent(this, activity_eliminar_registro::class.java)
            startActivity(activityEliminarRegistro)
        }

        tarjeta2.setOnClickListener {
            val activityDiagnosticosVacio = Intent(this, activity_diagnosticos_vacio::class.java)
            startActivity(activityDiagnosticosVacio)
        }

        editar3.setOnClickListener {
            val activityEditar = Intent(this, activity_editar_diagnostico::class.java)
            activityEditar.putExtra("txtTipoDiagnostico", "Presuntivo")
            activityEditar.putExtra("txtSintomas", "Pequeños ácaros en las eses")
            activityEditar.putExtra("txtTemperatura", "25")
            activityEditar.putExtra("txtPeso", "2.6")
            activityEditar.putExtra("txtDiagnostico", "Paracitos")
            activityEditar.putExtra("txtGravedad", "Leve")
            activityEditar.putExtra("txtFecha", "2026-08-12")
            startActivity(activityEditar)
        }

        eliminar3.setOnClickListener {
            val activityEliminarRegistro = Intent(this, activity_eliminar_registro::class.java)
            startActivity(activityEliminarRegistro)
        }

        tarjeta3.setOnClickListener {
            val activityDiagnosticosVacio = Intent(this, activity_diagnosticos_vacio::class.java)
            startActivity(activityDiagnosticosVacio)
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
