package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import android.util.Patterns
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class activity_nuevo_cliente : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nuevo_cliente)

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
        val ajustes = findViewById<ImageView>(R.id.btnAjustes)
        val logo = findViewById<ImageView>(R.id.imgLogoVeterinaria)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)
        val menuOpciones = findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)
        val guardar = findViewById<Button>(R.id.btnGuardar)
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)
        val menuNuevoCliente = findViewById<TextView>(R.id.menuNuevoCliente)

        val nombre = findViewById<EditText>(R.id.txtNombreCliente)
        val apellidos = findViewById<EditText>(R.id.txtApellidosCliente)
        val direccion = findViewById<EditText>(R.id.txtDireccionCliente)
        val telefono = findViewById<EditText>(R.id.txtTelefonoCliente)
        val correo = findViewById<EditText>(R.id.txtCorreoCliente)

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
            val campos = listOf(nombre, apellidos, direccion, telefono, correo)
            campos.forEach { it.error = null }
            val vacio = campos.firstOrNull { it.text.toString().isBlank() }
            if (vacio != null) {
                vacio.error = getString(R.string.cliente_campo_requerido)
                vacio.requestFocus()
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(correo.text.toString().trim()).matches()) {
                correo.error = getString(R.string.cliente_correo_invalido)
                correo.requestFocus()
                return@setOnClickListener
            }
            guardar.isEnabled = false
            val db = DatabaseHelper(this)
            val id = try {
                db.registrarCliente(nombre.text.toString().trim(), apellidos.text.toString().trim(),
                    direccion.text.toString().trim(), telefono.text.toString().trim(), correo.text.toString().trim())
            } finally {
                db.close()
            }
            if (id != -1L) {
                Toast.makeText(this, R.string.cliente_registrado, Toast.LENGTH_SHORT).show()
                val activityClientes = Intent(this, activity_clientes::class.java)
                activityClientes.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                startActivity(activityClientes)
                finish()
            } else {
                guardar.isEnabled = true
                Toast.makeText(this, R.string.cliente_error_guardar, Toast.LENGTH_LONG).show()
            }
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        menuNuevoCliente.setOnClickListener {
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
