package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class activity_registro : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        dbHelper = DatabaseHelper(this)

        val registrar = findViewById<Button>(R.id.btnRegistrar)
        val etNombre = findViewById<EditText>(R.id.txtNombre)
        val etApellido = findViewById<EditText>(R.id.txtApellidos)
        val etDireccion = findViewById<EditText>(R.id.txtDireccion)
        val etTelefono = findViewById<EditText>(R.id.txtTelefono)
        val etCorreo = findViewById<EditText>(R.id.txtCorreo)
        val etUsuario = findViewById<EditText>(R.id.txtUsuarioRegistro)
        val etContrasena = findViewById<EditText>(R.id.txtContrasenaRegistro)
        val etRepetirContrasena = findViewById<EditText>(R.id.txtRepetirContrasena)
        val lblRegresarLogin = findViewById<TextView>(R.id.lblRegresarLogin)

        registrar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val apellido = etApellido.text.toString().trim()
            val direccion = etDireccion.text.toString().trim()
            val telefono = etTelefono.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val usuario = etUsuario.text.toString().trim()
            val contrasena = etContrasena.text.toString().trim()
            val repetirContrasena = etRepetirContrasena.text.toString().trim()

            if (nombre.isEmpty() || apellido.isEmpty() || direccion.isEmpty() ||
                telefono.isEmpty() || correo.isEmpty() || usuario.isEmpty() ||
                contrasena.isEmpty() || repetirContrasena.isEmpty()) {
                Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (contrasena != repetirContrasena) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val registro = dbHelper.registrarPersonal(nombre, apellido, direccion, telefono, correo, usuario, contrasena)

            if (registro) {
                Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, activity_login::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(intent)
                finish()
            } else if (dbHelper.usuarioOcupado(usuario, -1)) {
                etUsuario.error = getString(R.string.ajustes_usuario_ocupado)
                etUsuario.requestFocus()
            } else {
                Toast.makeText(this, "Error al registrar", Toast.LENGTH_SHORT).show()
            }
        }

        lblRegresarLogin.setOnClickListener {
            val intent = Intent(this, activity_login::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}

