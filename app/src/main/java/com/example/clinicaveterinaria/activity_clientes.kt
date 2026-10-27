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
        val menuNuevoCliente = findViewById<TextView>(R.id.menuNuevoCliente)
        val menuOpciones = findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)

        val buscar = findViewById<EditText>(R.id.txtBuscar)
        buscar.setText(intent.getStringExtra("busqueda") ?: "")
        buscar.doAfterTextChanged { cargarClientes() }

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

        clientes.setOnClickListener {
            findViewById<EditText>(R.id.txtBuscar).setText("")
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
                    tarjeta.findViewById<TextView>(R.id.textoRegistro1).text = getString(
                        R.string.cliente_datos, id, nombre, apellidos,
                        direccion, telefono, correo)
                    tarjeta.findViewById<ImageView>(R.id.btnEditar1).setOnClickListener {
                        val activityEditar = Intent(this, activity_editar_cliente::class.java)
                        activityEditar.putExtra("txtIdCliente", id.toString())
                        activityEditar.putExtra("txtNombreCliente", nombre)
                        activityEditar.putExtra("txtApellidosCliente", apellidos)
                        activityEditar.putExtra("txtDireccionCliente", direccion)
                        activityEditar.putExtra("txtTelefonoCliente", telefono)
                        activityEditar.putExtra("txtCorreoCliente", correo)
                        startActivity(activityEditar)
                    }
                    tarjeta.findViewById<ImageView>(R.id.btnEliminar1).setOnClickListener {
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
