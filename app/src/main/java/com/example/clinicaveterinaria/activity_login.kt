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
    private var intentos = 0
    private val maxIntentos = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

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

        intentos = savedInstanceState?.getInt("intentos") ?: 0

        ingresar.isEnabled = intentos < maxIntentos
        usuario.isEnabled = intentos < maxIntentos
        contrasena.isEnabled = intentos < maxIntentos

        ingresar.setOnClickListener {
            if (usuario.text.toString().isBlank() || contrasena.text.toString().isEmpty()) {
                Toast.makeText(this, "Introduce Usuario Y Contraseña", Toast.LENGTH_SHORT).show()
            } else if (usuario.text.toString() == "admin" && contrasena.text.toString() == "1234") {
                intentos = 0
                Toast.makeText(this, "Bienvenido al Sistema", Toast.LENGTH_SHORT).show()
                val activityMenu = Intent(this, activity_inicio::class.java)
                startActivity(activityMenu)
            } else {
                intentos++
                val intentosRestantes = maxIntentos - intentos
                if (intentos >= maxIntentos) {
                    ingresar.isEnabled = false
                    usuario.isEnabled = false
                    contrasena.isEnabled = false
                    Toast.makeText(this, "Acceso bloqueado por superar los 3 intentos", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Usuario o Contraseña Incorrectos. Te quedan $intentosRestantes intentos", Toast.LENGTH_SHORT).show()
                }
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("intentos", intentos)
        super.onSaveInstanceState(outState)
    }
}
