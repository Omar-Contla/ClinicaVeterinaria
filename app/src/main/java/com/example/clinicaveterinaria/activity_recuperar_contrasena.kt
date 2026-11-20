package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import android.util.Patterns
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class activity_recuperar_contrasena : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recuperar_contrasena)

        val recuperar = findViewById<Button>(R.id.btnRecuperar)
        val regresar = findViewById<TextView>(R.id.lblRegresarInicio)

        val usuario = findViewById<EditText>(R.id.txtUsuarioRecuperacion)
        val correo = findViewById<EditText>(R.id.txtCorreoRecuperacion)
        val nueva = findViewById<EditText>(R.id.txtNuevaClaveRecuperacion)
        val confirmar = findViewById<EditText>(R.id.txtConfirmarClaveRecuperacion)

        recuperar.setOnClickListener {
            val campos = listOf(usuario, correo, nueva, confirmar)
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
            if (nueva.text.toString() != confirmar.text.toString()) {
                confirmar.error = getString(R.string.recuperar_no_coinciden)
                confirmar.requestFocus()
                return@setOnClickListener
            }
            recuperar.isEnabled = false
            val db = DatabaseHelper(this)
            val actualizado = try {
                db.recuperarContrasena(usuario.text.toString().trim(), correo.text.toString().trim(), nueva.text.toString())
            } catch (e: android.database.SQLException) {
                false
            } finally {
                db.close()
            }
            if (actualizado) {
                Toast.makeText(this, R.string.recuperar_exito, Toast.LENGTH_LONG).show()
                volverAlLogin()
            } else {
                recuperar.isEnabled = true
                Toast.makeText(this, R.string.recuperar_error, Toast.LENGTH_LONG).show()
            }
        }

        regresar.setOnClickListener { volverAlLogin() }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun volverAlLogin() {
        val login = Intent(this, activity_login::class.java)
        login.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(login)
        finish()
    }
}
