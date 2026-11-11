package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.util.Patterns
import android.widget.Toast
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

        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
        bottomNav?.selectedItemId = R.id.nav_clientes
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

        val idCliente = intent.getStringExtra("txtIdCliente")?.toLongOrNull()
        txtIdCliente.isEnabled = false
        if (idCliente == null || idCliente <= 0) {
            Toast.makeText(this, R.string.cliente_error_actualizar, Toast.LENGTH_LONG).show()
            finish()
            return
        }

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

        logo.setOnClickListener {
            val activityInicio = Intent(this, MenuPrincipal::class.java)
            activityInicio.putExtra("target_tab", R.id.nav_home)
            activityInicio.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(activityInicio)
            finish()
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

        guardar.setOnClickListener {
            val campos = listOf(txtNombreCliente, txtApellidosCliente, txtDireccionCliente, txtTelefonoCliente, txtCorreoCliente)
            campos.forEach { it.error = null }
            val vacio = campos.firstOrNull { it.text.toString().isBlank() }
            if (vacio != null) {
                vacio.error = getString(R.string.cliente_campo_requerido)
                vacio.requestFocus()
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(txtCorreoCliente.text.toString().trim()).matches()) {
                txtCorreoCliente.error = getString(R.string.cliente_correo_invalido)
                txtCorreoCliente.requestFocus()
                return@setOnClickListener
            }
            guardar.isEnabled = false
            val db = DatabaseHelper(this)
            val actualizado = try {
                db.actualizarCliente(idCliente, txtNombreCliente.text.toString().trim(), txtApellidosCliente.text.toString().trim(),
                    txtDireccionCliente.text.toString().trim(), txtTelefonoCliente.text.toString().trim(), txtCorreoCliente.text.toString().trim())
            } finally {
                db.close()
            }
            if (actualizado) {
                Toast.makeText(this, R.string.cliente_actualizado, Toast.LENGTH_SHORT).show()
                finish()
            } else {
                guardar.isEnabled = true
                Toast.makeText(this, R.string.cliente_error_actualizar, Toast.LENGTH_LONG).show()
            }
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
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
    }
}
