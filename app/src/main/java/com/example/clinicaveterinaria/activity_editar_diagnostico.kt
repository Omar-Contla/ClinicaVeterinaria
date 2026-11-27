package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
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
import com.example.clinicaveterinaria.activity_nuevo_diagnostico.Companion.configurarSelectoresDiagnostico

class activity_editar_diagnostico : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_diagnostico)

        MenuPrincipal.configurarNavegacionFormulario(this, R.id.nav_diagnosticos)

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
        val spnClienteDiagnostico = findViewById<Spinner>(R.id.spnClienteDiagnostico)
        val spnMascotaDiagnostico = findViewById<Spinner>(R.id.spnMascotaDiagnostico)
        val txtPersonalDiagnostico = findViewById<EditText>(R.id.txtPersonalDiagnostico)
        val txtTipoDiagnostico = findViewById<EditText>(R.id.txtTipoDiagnostico)
        val txtSintomas = findViewById<EditText>(R.id.txtSintomas)
        val txtTemperatura = findViewById<EditText>(R.id.txtTemperatura)
        val txtPeso = findViewById<EditText>(R.id.txtPeso)
        val txtDiagnostico = findViewById<EditText>(R.id.txtDiagnostico)
        val txtGravedad = findViewById<EditText>(R.id.txtGravedad)
        val txtFecha = findViewById<EditText>(R.id.txtFecha)
        val txtHora = findViewById<EditText>(R.id.txtHora)
        val txtEstadoTratamiento = findViewById<EditText>(R.id.txtEstadoTratamiento)

        txtIdDiagnostico.isEnabled = false

        val dbMascotas = DatabaseHelper(this)
        val listaMascotas = try {
            dbMascotas.obtenerMascotas()
        } finally {
            dbMascotas.close()
        }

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
        val adapterClientes = ArrayAdapter(this, R.layout.item_spinner_cliente, opcionesClientes)
        adapterClientes.setDropDownViewResource(R.layout.item_spinner_dropdown)
        spnClienteDiagnostico.adapter = adapterClientes

        var mascotasDelCliente = listaMascotas
        var clienteFiltrado = -1
        val opcionesMascotas = mutableListOf<String>()
        val adapterMascotas = ArrayAdapter(this, R.layout.item_spinner_cliente, opcionesMascotas)
        adapterMascotas.setDropDownViewResource(R.layout.item_spinner_dropdown)
        spnMascotaDiagnostico.adapter = adapterMascotas

        fun mostrarMascotasDe(idCliente: Int) {
            clienteFiltrado = idCliente
            mascotasDelCliente = if (idCliente == -1) listaMascotas else listaMascotas.filter { it.id_cliente == idCliente }
            opcionesMascotas.clear()
            if (mascotasDelCliente.isEmpty()) {
                opcionesMascotas.add(getString(R.string.sin_mascotas_registradas))
            } else {
                opcionesMascotas.add(getString(R.string.seleccionar_mascota))
                mascotasDelCliente.forEach { mascota ->
                    opcionesMascotas.add("${mascota.id_mascota} - ${mascota.nombre} (${mascota.especie})")
                }
            }
            adapterMascotas.notifyDataSetChanged()
            spnMascotaDiagnostico.setSelection(0)
        }
        mostrarMascotasDe(-1)

        spnClienteDiagnostico.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val idCliente = if (position > 0) listaClientes[position - 1].id_cliente else -1
                if (idCliente != clienteFiltrado) mostrarMascotasDe(idCliente)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val idDiagnostico = intent.getIntExtra("id_diagnostico", -1)
        if (idDiagnostico != -1) {
            txtIdDiagnostico.setText(idDiagnostico.toString())
        }

        val idMascota = intent.getIntExtra("id_mascota", -1)
        val mascotaGuardada = listaMascotas.firstOrNull { it.id_mascota == idMascota }
        if (mascotaGuardada != null) {
            val idxCliente = listaClientes.indexOfFirst { it.id_cliente == mascotaGuardada.id_cliente }
            if (idxCliente != -1) {
                spnClienteDiagnostico.setSelection(idxCliente + 1)
                mostrarMascotasDe(mascotaGuardada.id_cliente)
            }
            val idx = mascotasDelCliente.indexOfFirst { it.id_mascota == idMascota }
            if (idx != -1) {
                spnMascotaDiagnostico.setSelection(idx + 1)
            }
        }

        intent.getStringExtra("personal")?.let { txtPersonalDiagnostico.setText(it) }
        intent.getStringExtra("tipo")?.let { txtTipoDiagnostico.setText(it) }
        intent.getStringExtra("sintomas")?.let { txtSintomas.setText(it) }
        intent.getStringExtra("temperatura")?.let { txtTemperatura.setText(it) }
        intent.getStringExtra("peso")?.let { txtPeso.setText(it) }
        intent.getStringExtra("diagnostico")?.let { txtDiagnostico.setText(it) }
        intent.getStringExtra("gravedad")?.let { txtGravedad.setText(it) }
        intent.getStringExtra("fecha")?.let { txtFecha.setText(it) }
        intent.getStringExtra("hora")?.let { txtHora.setText(it) }
        intent.getStringExtra("estado")?.let { txtEstadoTratamiento.setText(it) }

        configurarSelectoresDiagnostico(txtTipoDiagnostico, txtFecha, txtHora, txtEstadoTratamiento, txtGravedad, txtPersonalDiagnostico)

        cancelar.setOnClickListener {
            finish()
        }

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

        menuAjustes.setOnClickListener {
            menuOpciones.visibility = View.GONE
            MenuPrincipal.volverASeccion(this, R.id.nav_ajustes)
        }

        guardar.setOnClickListener {
            val tipoStr = txtTipoDiagnostico.text.toString().trim()
            val estadoStr = txtEstadoTratamiento.text.toString().trim()

            if (txtPersonalDiagnostico.text.toString().isBlank() || tipoStr.isBlank() || estadoStr.isBlank() || txtSintomas.text.toString().isBlank() || txtTemperatura.text.toString().isBlank() ||
                txtPeso.text.toString().isBlank() || txtDiagnostico.text.toString().isBlank() ||
                txtGravedad.text.toString().isBlank() || txtFecha.text.toString().isBlank() ||
                txtHora.text.toString().isBlank()) {
                Toast.makeText(this, R.string.cliente_campo_requerido, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (listaClientes.isEmpty() || spnClienteDiagnostico.selectedItemPosition <= 0) {
                Toast.makeText(this, R.string.error_seleccionar_cliente, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (mascotasDelCliente.isEmpty() || spnMascotaDiagnostico.selectedItemPosition <= 0) {
                Toast.makeText(this, R.string.error_seleccionar_mascota, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val mascotaSel = mascotasDelCliente[spnMascotaDiagnostico.selectedItemPosition - 1]

            if (idDiagnostico != -1) {
                val db = DatabaseHelper(this)
                val exito = try {
                    db.actualizarDiagnostico(
                        idDiagnostico,
                        mascotaSel.id_mascota,
                        txtPersonalDiagnostico.text.toString().trim(),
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
