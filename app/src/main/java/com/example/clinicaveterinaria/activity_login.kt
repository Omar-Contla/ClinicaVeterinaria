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

class activity_login : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        dbHelper = DatabaseHelper(this)

        val usuario = findViewById<EditText>(R.id.txtUsuario)
        val contrasena = findViewById<EditText>(R.id.txtContrasena)
        val ingresar = findViewById<Button>(R.id.btnIngresar)
        val registrar = findViewById<TextView>(R.id.lblCrearCuenta)
        val recuperar = findViewById<TextView>(R.id.lblOlvideContrasena)

        registrar.setOnClickListener {
            val activityRegistro = Intent(this, activity_registro::class.java)
            startActivity(activityRegistro)
        }

        recuperar.setOnClickListener {
            val activityRecuperarContrasena = Intent(this, activity_recuperar_contrasena::class.java)
            startActivity(activityRecuperarContrasena)
        }

        ingresar.setOnClickListener {
            val usernameText = usuario.text.toString().trim()
            val passwordText = contrasena.text.toString()
            if (usernameText.isEmpty() || passwordText.isEmpty()) {
                Toast.makeText(this, "Por favor, ingrese un nombre de usuario y contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            } else {
                val isValidUser = dbHelper.validarUsuario(usernameText, passwordText)
                if (isValidUser) {
                    val userId = dbHelper.obtenerIdPersonal(usernameText, passwordText)
                    if (userId == null) return@setOnClickListener
                    getSharedPreferences("sesion_clinica", MODE_PRIVATE).edit()
                        .putInt("id_personal", userId).apply()
                    dbHelper.asignarRegistrosSinDueno(userId)
                    Toast.makeText(this, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MenuPrincipal::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Nombre de usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                }
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}

