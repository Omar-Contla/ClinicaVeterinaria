package com.example.clinicaveterinaria

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class activity_nueva_mascota : AppCompatActivity() {
    companion object {
        internal fun AppCompatActivity.configurarSelectoresMascota(especie: EditText, nacimiento: EditText) {
            configurarLista(
                especie,
                R.string.mascota_elegir_especie,
                R.array.especies_mascota,
                R.string.mascota_otra_especie to R.string.mascota_escribir_especie
            )
            configurarFecha(nacimiento, hastaHoy = true)
        }

        internal fun EditText.prepararSelector() {
            keyListener = null
            showSoftInputOnFocus = false
            isFocusableInTouchMode = false
            isFocusable = true
        }

        internal fun EditText.asignarSeleccion(valor: String) {
            setText(valor)
            error = null
        }

        internal fun AppCompatActivity.configurarLista(
            campo: EditText,
            titulo: Int,
            lista: Int,
            otraOpcion: Pair<Int, Int>? = null
        ) {
            campo.prepararSelector()
            campo.setOnClickListener {
                val actual = campo.text.toString()
                val opciones = resources.getStringArray(lista).toMutableList()
                if (actual.isNotBlank() && actual !in opciones) opciones.add(actual)
                val indiceOtra = opciones.size
                if (otraOpcion != null) opciones.add(getString(otraOpcion.first))

                AlertDialog.Builder(this)
                    .setTitle(titulo)
                    .setSingleChoiceItems(opciones.toTypedArray(), opciones.indexOf(actual)) { dialogo, indice ->
                        dialogo.dismiss()
                        if (otraOpcion != null && indice == indiceOtra) {
                            mostrarOtraOpcion(campo, otraOpcion.first, otraOpcion.second)
                        } else {
                            campo.asignarSeleccion(opciones[indice])
                        }
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            }
        }

        internal fun AppCompatActivity.configurarFecha(campo: EditText, hastaHoy: Boolean = false) {
            campo.prepararSelector()
            campo.setOnClickListener {
                val hoy = Calendar.getInstance()
                val maximo = hoy.takeIf { hastaHoy }
                val inicial = fechaInicial(campo.text.toString().trim(), hoy, maximo)
                val calendario = DatePickerDialog(this, { _, anio, mes, dia ->
                    campo.asignarSeleccion(String.format(Locale.ROOT, "%04d-%02d-%02d", anio, mes + 1, dia))
                }, inicial.get(Calendar.YEAR), inicial.get(Calendar.MONTH), inicial.get(Calendar.DAY_OF_MONTH))
                if (maximo != null) calendario.datePicker.maxDate = maximo.timeInMillis
                calendario.show()
            }
        }

        private fun AppCompatActivity.mostrarOtraOpcion(destino: EditText, titulo: Int, indicacion: Int) {
            val campo = EditText(this).apply {
                setSingleLine()
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                setHint(indicacion)
            }
            val margen = (24 * resources.displayMetrics.density).toInt()
            val contenedor = FrameLayout(this).apply {
                setPadding(margen, 0, margen, 0)
                addView(campo)
            }
            val dialogo = AlertDialog.Builder(this)
                .setTitle(titulo)
                .setView(contenedor)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, null)
                .show()
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val texto = campo.text.toString().trim()
                if (texto.isEmpty()) {
                    campo.error = getString(R.string.cliente_campo_requerido)
                } else {
                    destino.asignarSeleccion(texto)
                    dialogo.dismiss()
                }
            }
        }

        private fun fechaInicial(texto: String, hoy: Calendar, maximo: Calendar?): Calendar {
            val formato = when {
                texto.matches(Regex("[0-9]{4}-[0-9]{1,2}-[0-9]{1,2}")) -> "yyyy-M-d"
                texto.matches(Regex("[0-9]{1,2}/[0-9]{1,2}/[0-9]{4}")) -> "d/M/yyyy"
                texto.matches(Regex("[0-9]{1,2}/[0-9]{1,2}/[0-9]{2}")) -> "d/M/yy"
                else -> return hoy
            }
            val posicion = ParsePosition(0)
            val fecha = SimpleDateFormat(formato, Locale.ROOT).apply { isLenient = false }.parse(texto, posicion)
            if (fecha == null || posicion.index != texto.length || (maximo != null && fecha.after(maximo.time))) return hoy
            return Calendar.getInstance().apply { time = fecha }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nueva_mascota)

        MenuPrincipal.configurarNavegacionFormulario(this, R.id.nav_mascotas)

        val logo = findViewById<ImageView>(R.id.imgLogoVeterinaria)
        val menuNuevoCliente = findViewById<TextView>(R.id.menuNuevoCliente)
        val menuOpciones = findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)
        val guardar = findViewById<Button>(R.id.btnGuardar)
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)

        val spnClienteMascota = findViewById<Spinner>(R.id.spnClienteMascota)
        val especie = findViewById<EditText>(R.id.txtEspecie)
        val fechaNacimiento = findViewById<EditText>(R.id.txtFechaNacimiento)
        configurarSelectoresMascota(especie, fechaNacimiento)
        val rbMacho = findViewById<RadioButton>(R.id.rbMacho)
        val rbEsterilizadoSi = findViewById<RadioButton>(R.id.rbEsterilizadoSi)

        val dbClientes = DatabaseHelper(this)
        val listaClientes = try {
            dbClientes.obtenerListaClientes()
        } finally {
            dbClientes.close()
        }

        val opcionesClientes = mutableListOf<String>()
        if (listaClientes.isEmpty()) {
            opcionesClientes.add(getString(R.string.sin_clientes_registrados))
        } else {
            opcionesClientes.add(getString(R.string.seleccionar_cliente))
            listaClientes.forEach { cliente ->
                opcionesClientes.add("${cliente.id_cliente} - ${cliente.nombre} ${cliente.apellidos}")
            }
        }

        val adapterSpinner = ArrayAdapter(this, R.layout.item_spinner_cliente, opcionesClientes)
        adapterSpinner.setDropDownViewResource(R.layout.item_spinner_dropdown)
        spnClienteMascota.adapter = adapterSpinner

        logo.setOnClickListener {
            MenuPrincipal.volverASeccion(this, R.id.nav_home)
        }

        menuNuevoCliente.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityNuevoCliente = Intent(this, activity_nuevo_cliente::class.java)
            startActivity(activityNuevoCliente)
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

        guardar.setOnClickListener {
            val nombre = findViewById<EditText>(R.id.txtNombreMascota)
            val raza = findViewById<EditText>(R.id.txtRaza)
            val color = findViewById<EditText>(R.id.txtColor)
            val chip = findViewById<EditText>(R.id.txtChip)

            val campos = listOf(nombre, especie, raza, fechaNacimiento, color)
            campos.forEach { it.error = null }
            val vacio = campos.firstOrNull { it.text.toString().isBlank() }
            if (vacio != null) {
                vacio.error = getString(R.string.cliente_campo_requerido)
                vacio.requestFocus()
                return@setOnClickListener
            }

            if (listaClientes.isEmpty() || spnClienteMascota.selectedItemPosition <= 0) {
                Toast.makeText(this, R.string.error_seleccionar_cliente, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val clienteSeleccionado = listaClientes[spnClienteMascota.selectedItemPosition - 1]
            val numero_id_cliente = clienteSeleccionado.id_cliente

            val sexo = if (rbMacho.isChecked) "Macho" else "Hembra"
            val esterilizado = if (rbEsterilizadoSi.isChecked) "Sí" else "No"

            guardar.isEnabled = false
            val db = DatabaseHelper(this)
            val resultado = try {
                db.registrarMascota(
                    numero_id_cliente,
                    nombre.text.toString().trim(),
                    especie.text.toString().trim(),
                    raza.text.toString().trim(),
                    fechaNacimiento.text.toString().trim(),
                    sexo,
                    color.text.toString().trim(),
                    chip.text.toString().trim(),
                    esterilizado
                )
            } finally {
                db.close()
            }
            if (resultado > 0) {
                Toast.makeText(this, R.string.registro_guardado, Toast.LENGTH_SHORT).show()
                val menu = Intent(this, MenuPrincipal::class.java)
                menu.putExtra("target_tab", R.id.nav_mascotas)
                menu.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(menu)
                finish()
            } else {
                guardar.isEnabled = true
                Toast.makeText(this, R.string.registro_error_mascota, Toast.LENGTH_LONG).show()
            }
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        menuNuevaMascota.setOnClickListener {
            menuOpciones.visibility = View.GONE
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
    }
}
