package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ClientesFragment : Fragment() {
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var rvClientes: RecyclerView
    private lateinit var clienteAdapter: ClientesAdapter
    private lateinit var menuOpciones: ConstraintLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_clientes, container, false)
        dbHelper = DatabaseHelper(requireContext())

        rvClientes = rootView.findViewById(R.id.rvClientes)
        rvClientes.layoutManager = LinearLayoutManager(requireContext())
        clienteAdapter = ClientesAdapter(obtenerClientes(),
            onEditarClick = { cliente ->
                val editar = Intent(requireContext(), activity_editar_cliente::class.java)
                editar.putExtra("txtIdCliente", cliente.id_cliente.toString())
                editar.putExtra("txtNombreCliente", cliente.nombre)
                editar.putExtra("txtApellidosCliente", cliente.apellidos)
                editar.putExtra("txtDireccionCliente", cliente.direccion)
                editar.putExtra("txtTelefonoCliente", cliente.telefono)
                editar.putExtra("txtCorreoCliente", cliente.correo)
                startActivity(editar)
            },
            onEliminarClick = { cliente ->
                startActivity(Intent(requireContext(), activity_eliminar_registro::class.java).apply {
                    putExtra(activity_eliminar_registro.EXTRA_TIPO, activity_eliminar_registro.TIPO_CLIENTE)
                    putExtra(activity_eliminar_registro.EXTRA_ID, cliente.id_cliente.toLong())
                    putExtra(activity_eliminar_registro.EXTRA_NOMBRE, "${cliente.nombre} ${cliente.apellidos}")
                })
            },
            onItemClick = { (activity as? MenuPrincipal)?.selectTab(R.id.nav_mascotas) })
        rvClientes.adapter = clienteAdapter

        menuOpciones = rootView.findViewById(R.id.menuOpciones)

        rootView.findViewById<FloatingActionButton>(R.id.fabAgregarCliente)?.setOnClickListener {
            startActivity(Intent(requireContext(), activity_nuevo_cliente::class.java))
        }

rootView.findViewById<ImageView>(R.id.imgLogoVeterinaria)?.setOnClickListener {
            (activity as? MenuPrincipal)?.selectTab(R.id.nav_home)
        }

        rootView.findViewById<TextView>(R.id.btnMenu)?.setOnClickListener {
            menuOpciones.visibility = if (menuOpciones.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        rootView.findViewById<TextView>(R.id.menuNuevoCliente)?.setOnClickListener {
            menuOpciones.visibility = View.GONE
            startActivity(Intent(requireContext(), activity_nuevo_cliente::class.java))
        }

        rootView.findViewById<TextView>(R.id.menuNuevaMascota)?.setOnClickListener {
            menuOpciones.visibility = View.GONE
            startActivity(Intent(requireContext(), activity_nueva_mascota::class.java))
        }

        rootView.findViewById<TextView>(R.id.menuNuevoDiagnostico)?.setOnClickListener {
            menuOpciones.visibility = View.GONE
            startActivity(Intent(requireContext(), activity_nuevo_diagnostico::class.java))
        }

        rootView.findViewById<TextView>(R.id.menuAjustes)?.setOnClickListener {
            menuOpciones.visibility = View.GONE
            startActivity(Intent(requireContext(), MenuPrincipal::class.java).putExtra("target_tab", R.id.nav_ajustes).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        }

        rootView.findViewById<EditText>(R.id.txtBuscar).doAfterTextChanged {
            mostrarClientes(rootView, it?.toString() ?: "")
        }
        return rootView
    }

    private fun mostrarClientes(rootView: View, busqueda: String) {
        val clientes = obtenerClientes(busqueda)
        clienteAdapter.actualizarLista(clientes)
        val hayRegistros = busqueda.isNotBlank() || clientes.isNotEmpty() || dbHelper.contarClientes() > 0
        val buscar = rootView.findViewById<EditText>(R.id.txtBuscar)
        if (!hayRegistros && buscar.text.isNotEmpty()) buscar.setText("")
        buscar.visibility = if (hayRegistros) View.VISIBLE else View.GONE
        rootView.findViewById<View>(R.id.imgBuscar).visibility = buscar.visibility
        rootView.findViewById<TextView>(R.id.lblClientesVacios).apply {
            visibility = if (clientes.isEmpty()) View.VISIBLE else View.GONE
            setText(if (busqueda.isBlank()) R.string.clientes_sin_registros else R.string.clientes_sin_coincidencias)
        }
    }

    private fun obtenerClientes(busqueda: String = ""): List<Cliente> {
        val lista = mutableListOf<Cliente>()
        try {
            dbHelper.consultarClientes(busqueda).use { cursor ->
                while (cursor.moveToNext()) {
                    lista.add(Cliente(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id_cliente")),
                        cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                        cursor.getString(cursor.getColumnIndexOrThrow("apellidos")),
                        cursor.getString(cursor.getColumnIndexOrThrow("direccion")),
                        cursor.getString(cursor.getColumnIndexOrThrow("telefono")),
                        cursor.getString(cursor.getColumnIndexOrThrow("correo"))
                    ))
                }
            }
        } catch (e: android.database.SQLException) {
            Toast.makeText(requireContext(), R.string.cliente_error_consultar, Toast.LENGTH_LONG).show()
        }
        return lista
    }

    override fun onResume() {
        super.onResume()
        val rootView = view ?: return
        val busqueda = rootView.findViewById<EditText>(R.id.txtBuscar).text.toString()
        mostrarClientes(rootView, busqueda)
    }

    override fun onDestroyView() {
        rvClientes.adapter = null
        dbHelper.close()
        super.onDestroyView()
    }
}
