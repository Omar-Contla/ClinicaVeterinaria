package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class activity_editar_diagnostico : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_diagnostico)

        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
        bottomNav?.selectedItemId = R.id.nav_diagnosticos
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
                R.id.nav_diagnosticos -> true
                R.id.nav_ajustes -> {
                    startActivity(Intent(this, MenuPrincipal::class.java).putExtra("target_tab", R.id.nav_ajustes).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    finish()
                    true
                }
                else -> false
            }
        }

        val logo = findViewById<ImageView>(R.id.imgLogoVeterinaria)
        val menuNuevoCliente = findViewById<TextView>(R.id.menuNuevoCliente)
        val menuOpciones = findViewById<ConstraintLayout>(R.id.menuOpciones)
        val menuNuevaMascota = findViewById<TextView>(R.id.menuNuevaMascota)
        val menuAjustes = findViewById<TextView>(R.id.menuAjustes)
        val guardar = findViewById<Button>(R.id.btnGuardar)
        val abrirMenu = findViewById<TextView>(R.id.btnMenu)
        val menuNuevoDiagnostico = findViewById<TextView>(R.id.menuNuevoDiagnostico)
        val cancelar = findViewById<Button>(R.id.btnCancelarEdicion)

        val txtIdDiagnostico = findViewById<EditText>(R.id.txtIdDiagnostico)
        val spnMascotaDiagnostico = findViewById<Spinner>(R.id.spnMascotaDiagnostico)
        val spnPersonalDiagnostico = findViewById<Spinner>(R.id.spnPersonalDiagnostico)
        val txtTipoDiagnosticoView = findViewById<View>(R.id.txtTipoDiagnostico)
        val txtSintomas = findViewById<EditText>(R.id.txtSintomas)
        val txtTemperatura = findViewById<EditText>(R.id.txtTemperatura)
        val txtPeso = findViewById<EditText>(R.id.txtPeso)
        val txtDiagnostico = findViewById<EditText>(R.id.txtDiagnostico)
        val txtGravedad = findViewById<EditText>(R.id.txtGravedad)
        val txtFecha = findViewById<EditText>(R.id.txtFecha)
        val txtHora = findViewById<EditText>(R.id.txtHora)
        val txtEstadoTratamientoView = findViewById<View>(R.id.txtEstadoTratamiento)

        txtIdDiagnostico.isEnabled = false

        val dbMascotas = DatabaseHelper(this)
        val listaMascotas = try {
            dbMascotas.obtenerMascotas()
        } finally {
            dbMascotas.close()
        }

        val dbPersonal = DatabaseHelper(this)
        val listaPersonal = try {
            dbPersonal.obtenerListaPersonal()
        } finally {
            dbPersonal.close()
        }

        val opcionesMascotas = mutableListOf<String>()
        if (listaMascotas.isEmpty()) {
            opcionesMascotas.add(getString(R.string.sin_mascotas_registradas))
        } else {
            opcionesMascotas.add(getString(R.string.seleccionar_mascota))
            listaMascotas.forEach { mascota ->
                opcionesMascotas.add("${mascota.id_mascota} - ${mascota.nombre} (${mascota.especie})")
            }
        }
        val adapterMascotas = ArrayAdapter(this, R.layout.item_spinner_cliente, opcionesMascotas)
        adapterMascotas.setDropDownViewResource(R.layout.item_spinner_dropdown)
        spnMascotaDiagnostico.adapter = adapterMascotas

        val opcionesPersonal = mutableListOf<String>()
        if (listaPersonal.isEmpty()) {
            opcionesPersonal.add(getString(R.string.sin_personal_registrado))
        } else {
            opcionesPersonal.add(getString(R.string.seleccionar_personal))
            listaPersonal.forEach { p ->
                opcionesPersonal.add("${p.id_personal} - ${p.nombre} ${p.apellidos}")
            }
        }
        val adapterPersonal = ArrayAdapter(this, R.layout.item_spinner_cliente, opcionesPersonal)
        adapterPersonal.setDropDownViewResource(R.layout.item_spinner_dropdown)
        spnPersonalDiagnostico.adapter = adapterPersonal

        val idDiagnostico = intent.getIntExtra("id_diagnostico", -1)
        if (idDiagnostico != -1) {
            txtIdDiagnostico.setText(idDiagnostico.toString())
        }

        val idMascota = intent.getIntExtra("id_mascota", -1)
        if (idMascota != -1 && listaMascotas.isNotEmpty()) {
            val idx = listaMascotas.indexOfFirst { it.id_mascota == idMascota }
            if (idx != -1) {
                spnMascotaDiagnostico.setSelection(idx + 1)
            }
        }

        val idPersonal = intent.getIntExtra("id_personal", -1)
        if (idPersonal != -1 && listaPersonal.isNotEmpty()) {
            val idx = listaPersonal.indexOfFirst { it.id_personal == idPersonal }
            if (idx != -1) {
                spnPersonalDiagnostico.setSelection(idx + 1)
            }
        }

        intent.getStringExtra("tipo")?.let {
            if (txtTipoDiagnosticoView is EditText) txtTipoDiagnosticoView.setText(it)
            else if (txtTipoDiagnosticoView is TextView) txtTipoDiagnosticoView.text = it
        }
        intent.getStringExtra("sintomas")?.let { txtSintomas.setText(it) }
        intent.getStringExtra("temperatura")?.let { txtTemperatura.setText(it) }
        intent.getStringExtra("peso")?.let { txtPeso.setText(it) }
        intent.getStringExtra("diagnostico")?.let { txtDiagnostico.setText(it) }
        intent.getStringExtra("gravedad")?.let { txtGravedad.setText(it) }
        intent.getStringExtra("fecha")?.let { txtFecha.setText(it) }
        intent.getStringExtra("hora")?.let { txtHora.setText(it) }
        intent.getStringExtra("estado")?.let {
            if (txtEstadoTratamientoView is EditText) txtEstadoTratamientoView.setText(it)
            else if (txtEstadoTratamientoView is TextView) txtEstadoTratamientoView.text = it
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

        menuAjustes.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityAjustes = Intent(this, MenuPrincipal::class.java).putExtra("target_tab", R.id.nav_ajustes).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(activityAjustes)
        }

        guardar.setOnClickListener {
            val tipoStr = (txtTipoDiagnosticoView as? TextView)?.text?.toString()?.trim() ?: ""
            val estadoStr = (txtEstadoTratamientoView as? TextView)?.text?.toString()?.trim() ?: ""

            if (txtSintomas.text.toString().isBlank() || txtTemperatura.text.toString().isBlank() ||
                txtPeso.text.toString().isBlank() || txtDiagnostico.text.toString().isBlank() ||
                txtGravedad.text.toString().isBlank() || txtFecha.text.toString().isBlank() ||
                txtHora.text.toString().isBlank()) {
                Toast.makeText(this, R.string.cliente_campo_requerido, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (listaMascotas.isEmpty() || spnMascotaDiagnostico.selectedItemPosition <= 0) {
                Toast.makeText(this, R.string.error_seleccionar_mascota, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (listaPersonal.isEmpty() || spnPersonalDiagnostico.selectedItemPosition <= 0) {
                Toast.makeText(this, R.string.error_seleccionar_personal, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val mascotaSel = listaMascotas[spnMascotaDiagnostico.selectedItemPosition - 1]
            val personalSel = listaPersonal[spnPersonalDiagnostico.selectedItemPosition - 1]

            if (idDiagnostico != -1) {
                val db = DatabaseHelper(this)
                val exito = try {
                    db.actualizarDiagnostico(
                        idDiagnostico,
                        mascotaSel.id_mascota,
                        personalSel.id_personal,
                        tipoStr,
                        txtSintomas.text.toString().trim(),
                        txtTemperatura.text.toString().trim(),
                        txtPeso.text.toString().trim(),
                        txtDiagnostico.text.toString().trim(),
                        txtGravedad.text.toString().trim(),
                        txtFecha.text.toString().trim(),
                        txtHora.text.toString().trim(),
                        estadoStr
                    )
                } finally {
                    db.close()
                }
                if (exito) {
                    Toast.makeText(this, R.string.cliente_actualizado, Toast.LENGTH_SHORT).show()
                }
            }
            finish()
        }

        abrirMenu.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        menuNuevoDiagnostico.setOnClickListener {
            menuOpciones.visibility = View.GONE
            val activityNuevo = Intent(this, activity_nuevo_diagnostico::class.java)
            startActivity(activityNuevo)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
    }
}
