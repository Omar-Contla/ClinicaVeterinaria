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

class activity_editar_cliente : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_cliente)

        val clientes = findViewById<ImageView>(R.id.btnClientes)
        val mascotas = findViewById<ImageView>(R.id.btnMascotas)
        val diagnosticos = findViewById<ImageView>(R.id.btnDiagnosticos)
        val ajustes = findViewById<ImageView>(R.id.btnAjustes)
        val logo = findViewById<ImageView>(R.id.imgLogoVeterinaria)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)
        val menuOpciones = findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)
        val guardar = findViewById<Button>(R.id.btnGuardar)
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)
        val menuNuevoCliente = findViewById<TextView>(R.id.menuNuevoCliente)

        val cancelar = findViewById<Button>(R.id.btnCancelarEdicion)
        val txtNombreCliente = findViewById<TextView>(R.id.txtNombreCliente)
        val txtApellidosCliente = findViewById<TextView>(R.id.txtApellidosCliente)

        val txtIdCliente = findViewById<TextView>(R.id.txtIdCliente)

        val txtDireccionCliente = findViewById<TextView>(R.id.txtDireccionCliente)

        val txtTelefonoCliente = findViewById<TextView>(R.id.txtTelefonoCliente)

        val txtCorreoCliente = findViewById<TextView>(R.id.txtCorreoCliente)

        if (savedInstanceState == null) {
            txtCorreoCliente.text = intent.getStringExtra("txtCorreoCliente") ?: ""
            txtTelefonoCliente.text = intent.getStringExtra("txtTelefonoCliente") ?: ""
            txtDireccionCliente.text = intent.getStringExtra("txtDireccionCliente") ?: ""
            txtIdCliente.text = intent.getStringExtra("txtIdCliente") ?: ""
            txtNombreCliente.text = intent.getStringExtra("txtNombreCliente") ?: ""
            txtApellidosCliente.text = intent.getStringExtra("txtApellidosCliente") ?: ""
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

        guardar.setOnClickListener {
            finish()
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        menuNuevoCliente.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityNuevo = Intent(this, activity_nuevo_cliente::class.java)
            startActivity(activityNuevo)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
