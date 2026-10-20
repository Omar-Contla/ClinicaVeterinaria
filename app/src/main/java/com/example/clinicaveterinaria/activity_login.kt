
package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class activity_login : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_login)

        val btnIngresar = findViewById<Button>(R.id.btnIngresar)

        val lblCrearCuenta = findViewById<TextView>(R.id.lblCrearCuenta)

        val lblOlvideContrasena = findViewById<TextView>(R.id.lblOlvideContrasena)

        btnIngresar.setOnClickListener {
            val intent = Intent(this, activity_inicio::class.java)
            startActivity(intent)
        }

        lblCrearCuenta.setOnClickListener {
            val intent = Intent(this, activity_registro::class.java)
            startActivity(intent)
        }

        lblOlvideContrasena.setOnClickListener {
            val intent = Intent(this, activity_recuperar_contrasena::class.java)
            startActivity(intent)
        }
    }
}
