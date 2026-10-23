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

class activity_editar_diagnostico : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_diagnostico)

        val clientes = findViewById<ImageView>(R.id.btnClientes)
        val mascotas = findViewById<ImageView>(R.id.btnMascotas)
        val diagnosticos = findViewById<ImageView>(R.id.btnDiagnosticos)
        val ajustes = findViewById<ImageView>(R.id.btnAjustes)
        val logo = findViewById<ImageView>(R.id.imgLogoVeterinaria)
        val menuNuevoCliente = findViewById<TextView>(R.id.menuNuevoCliente)
        val menuOpciones = findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)
        val guardar = findViewById<Button>(R.id.btnGuardar)
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)

        val cancelar = findViewById<Button>(R.id.btnCancelarEdicion)
        val txtTipoDiagnostico = findViewById<TextView>(R.id.txtTipoDiagnostico)
        val txtSintomas = findViewById<TextView>(R.id.txtSintomas)
        val txtTemperatura = findViewById<TextView>(R.id.txtTemperatura)
        val txtPeso = findViewById<TextView>(R.id.txtPeso)
        val txtDiagnostico = findViewById<TextView>(R.id.txtDiagnostico)
        val txtGravedad = findViewById<TextView>(R.id.txtGravedad)
        val txtFecha = findViewById<TextView>(R.id.txtFecha)

        if (savedInstanceState == null) {
            txtTipoDiagnostico.text = intent.getStringExtra("txtTipoDiagnostico") ?: ""
            txtSintomas.text = intent.getStringExtra("txtSintomas") ?: ""
            txtTemperatura.text = intent.getStringExtra("txtTemperatura") ?: ""
            txtPeso.text = intent.getStringExtra("txtPeso") ?: ""
            txtDiagnostico.text = intent.getStringExtra("txtDiagnostico") ?: ""
            txtGravedad.text = intent.getStringExtra("txtGravedad") ?: ""
            txtFecha.text = intent.getStringExtra("txtFecha") ?: ""
        }

        cancelar.setOnClickListener {
            finish()
        }

        clientes.setOnClickListener {
            val activityClientes = Intent(this, activity_buscar_cliente::class.java)
            startActivity(activityClientes)
        }

        mascotas.setOnClickListener {
            val activityMascotas = Intent(this, activity_buscar_mascota::class.java)
            startActivity(activityMascotas)
        }

        diagnosticos.setOnClickListener {
            val activityDiagnosticos = Intent(this, activity_diagnosticos::class.java)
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

        menuAjustes.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityAjustes = Intent(this, activity_ajustes::class.java)
            startActivity(activityAjustes)
        }

        guardar.setOnClickListener {
            finish()
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        menuNuevoDiagnostico.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityNuevo = Intent(this, activity_nuevo_diagnostico::class.java)
            startActivity(activityNuevo)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
