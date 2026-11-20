package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class activity_eliminar_registro : AppCompatActivity() {
    companion object {
        const val EXTRA_TIPO = "tipo_registro"
        const val EXTRA_ID = "id_registro"
        const val EXTRA_NOMBRE = "nombre_registro"
        const val TIPO_CLIENTE = "cliente"
        const val TIPO_MASCOTA = "mascota"
        const val TIPO_DIAGNOSTICO = "diagnostico"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_eliminar_registro)

        val logo = findViewById<ImageView>(R.id.imgLogoVeterinaria)
        val menuNuevoCliente = findViewById<TextView>(R.id.menuNuevoCliente)
        val menuOpciones = findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)
        val cancelar = findViewById<Button>(R.id.btnCancelar)
        val confirmar = findViewById<Button>(R.id.btnConfirmar)
        val tipo = intent.getStringExtra(EXTRA_TIPO)
        val id = intent.getLongExtra(EXTRA_ID, -1L)
        val nombre = intent.getStringExtra(EXTRA_NOMBRE).orEmpty()
        val mensaje = findViewById<TextView>(R.id.mensajeConfirmacion)

        if (tipo !in setOf(TIPO_CLIENTE, TIPO_MASCOTA, TIPO_DIAGNOSTICO) || id < 1L) {
            Toast.makeText(this, R.string.registro_error_eliminar, Toast.LENGTH_LONG).show()
            finish()
            return
        }
        val seccion = when (tipo) {
            TIPO_CLIENTE -> R.id.nav_clientes
            TIPO_MASCOTA -> R.id.nav_mascotas
            else -> R.id.nav_diagnosticos
        }
        MenuPrincipal.configurarNavegacionFormulario(this, seccion)
        mensaje.text = getString(R.string.registro_confirmar_eliminar, nombre)

        logo.setOnClickListener {
            MenuPrincipal.volverASeccion(this, R.id.nav_home)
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
            MenuPrincipal.volverASeccion(this, R.id.nav_ajustes)
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        cancelar.setOnClickListener {
            finish()
        }

        confirmar.setOnClickListener {
            confirmar.isEnabled = false
            val db = DatabaseHelper(this)
            val eliminado = try {
                when (tipo) {
                    TIPO_CLIENTE -> db.eliminarCliente(id)
                    TIPO_MASCOTA -> db.eliminarMascota(id.toInt())
                    TIPO_DIAGNOSTICO -> db.eliminarDiagnostico(id.toInt())
                    else -> false
                }
            } catch (e: android.database.SQLException) {
                false
            } finally {
                db.close()
            }
            if (eliminado) {
                Toast.makeText(this, R.string.registro_eliminado, Toast.LENGTH_SHORT).show()
                finish()
            } else {
                confirmar.isEnabled = true
                Toast.makeText(this, R.string.registro_error_eliminar, Toast.LENGTH_LONG).show()
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
    }
}
