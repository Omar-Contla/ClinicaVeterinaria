package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class activity_clientes : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_clientes)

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
                    findViewById<EditText>(R.id.txtBuscar).setText("")
                    true
                }
                R.id.nav_mascotas -> {
                    startActivity(Intent(this, activity_mascotas::class.java))
                    finish()
                    true
                }
                R.id.nav_diagnosticos -> {
                    startActivity(Intent(this, activity_buscar_diagnostico::class.java))
                    finish()
                    true
                }
                R.id.nav_ajustes -> {
                    startActivity(Intent(this, activity_ajustes::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }

        findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAgregarCliente)?.setOnClickListener {
            val activityNuevoCliente = Intent(this, activity_nuevo_cliente::class.java)
            startActivity(activityNuevoCliente)
        }

        val volverInicio = findViewById<TextView>(R.id.btnVolverInicio)
        volverInicio.setOnClickListener {
            val activityInicio = Intent(this, MenuPrincipal::class.java)
            activityInicio.putExtra("target_tab", R.id.nav_home)
            activityInicio.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(activityInicio)
            finish()
        }

        val logo = findViewById<ImageView>(R.id.imgLogoVeterinaria)
        val menuNuevoCliente = findViewById<TextView>(R.id.menuNuevoCliente)
        val menuOpciones = findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)

        val buscar = findViewById<EditText>(R.id.txtBuscar)
        buscar.setText(intent.getStringExtra("busqueda") ?: "")
        buscar.doAfterTextChanged { cargarClientes() }

        logo.setOnClickListener {
            val activityInicio = Intent(this, MenuPrincipal::class.java)
            activityInicio.putExtra("target_tab", R.id.nav_home)
            activityInicio.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(activityInicio)
            finish()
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
            val activityAjustes = Intent(this, activity_ajustes::class.java)
            startActivity(activityAjustes)
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
    }

    override fun onResume() {
        super.onResume()
        cargarClientes()
    }

    private fun cargarClientes() {
        val lista = findViewById<LinearLayout>(R.id.listaClientes)
        val busqueda = findViewById<EditText>(R.id.txtBuscar).text.toString()
        val db = DatabaseHelper(this)
        try {
            db.consultarClientes(busqueda).use { cursor ->
                lista.removeAllViews()
                if (cursor.count == 0) {
                    val mensaje = TextView(this)
                    mensaje.setText(if (busqueda.isBlank()) R.string.cliente_lista_vacia else R.string.cliente_sin_resultados)
                    mensaje.setTextColor(android.graphics.Color.parseColor("#315851"))
                    mensaje.setPadding(12, 24, 12, 24)
                    lista.addView(mensaje)
                }
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow("id_cliente"))
                    val nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"))
                    val apellidos = cursor.getString(cursor.getColumnIndexOrThrow("apellidos"))
                    val direccion = cursor.getString(cursor.getColumnIndexOrThrow("direccion"))
                    val telefono = cursor.getString(cursor.getColumnIndexOrThrow("telefono"))
                    val correo = cursor.getString(cursor.getColumnIndexOrThrow("correo"))
                    val tarjeta = layoutInflater.inflate(R.layout.item_cliente, lista, false)
                    tarjeta.findViewById<TextView>(R.id.txtIdCliente)?.text = "ID: $id"
                    val nombreCompleto = if (apellidos.isNotBlank()) "$nombre $apellidos" else nombre
                    tarjeta.findViewById<TextView>(R.id.txtNombreCliente)?.text = "Nombre: $nombreCompleto"
                    tarjeta.findViewById<TextView>(R.id.txtDireccion)?.text = "Dirección: $direccion"
                    tarjeta.findViewById<TextView>(R.id.txtTelefono)?.text = "Teléfono: $telefono"
                    tarjeta.findViewById<TextView>(R.id.txtCorreo)?.text = "Correo: $correo"
                    tarjeta.findViewById<TextView>(R.id.textoRegistro1)?.text = getString(
                        R.string.cliente_datos, id, nombre, apellidos,
                        direccion, telefono, correo)
                    tarjeta.findViewById<android.widget.Button>(R.id.btnEditar1).setOnClickListener {
                        val activityEditar = Intent(this, activity_editar_cliente::class.java)
                        activityEditar.putExtra("txtIdCliente", id.toString())
                        activityEditar.putExtra("txtNombreCliente", nombre)
                        activityEditar.putExtra("txtApellidosCliente", apellidos)
                        activityEditar.putExtra("txtDireccionCliente", direccion)
                        activityEditar.putExtra("txtTelefonoCliente", telefono)
                        activityEditar.putExtra("txtCorreoCliente", correo)
                        startActivity(activityEditar)
                    }
                    tarjeta.findViewById<android.widget.Button>(R.id.btnEliminar1).setOnClickListener {
                        val activityEliminar = Intent(this, activity_eliminar_registro::class.java)
                        startActivity(activityEliminar)
                    }
                    tarjeta.setOnClickListener {
                        val activityMascotas = Intent(this, activity_mascotas::class.java)
                        startActivity(activityMascotas)
                    }
                    lista.addView(tarjeta)
                }
            }
        } catch (e: android.database.SQLException) {
            Toast.makeText(this, R.string.cliente_error_consultar, Toast.LENGTH_LONG).show()
        } finally {
            db.close()
        }
    }
}

