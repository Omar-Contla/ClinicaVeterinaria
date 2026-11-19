package com.example.clinicaveterinaria

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class ClientesAdapter(
    private var listaClientes: List<Cliente>,
    private val onEditarClick: (Cliente) -> Unit = {},
    private val onEliminarClick: (Cliente) -> Unit = {},
    private val onItemClick: (Cliente) -> Unit = {}
) : RecyclerView.Adapter<ClientesAdapter.ClienteViewHolder>() {

    class ClienteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtIdCliente: TextView = view.findViewById(R.id.txtIdCliente)
        val txtNombreCliente: TextView = view.findViewById(R.id.txtNombreCliente)
        val txtDireccion: TextView = view.findViewById(R.id.txtDireccion)
        val txtTelefono: TextView = view.findViewById(R.id.txtTelefono)
        val txtCorreo: TextView = view.findViewById(R.id.txtCorreo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cliente, parent, false)
        return ClienteViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
        val cliente = listaClientes[position]

        holder.txtIdCliente.text = "ID: ${cliente.id_cliente}"
        holder.txtNombreCliente.text = "${cliente.nombre} ${cliente.apellidos}"
        holder.txtDireccion.text = "Dirección: ${cliente.direccion}"
        holder.txtTelefono.text = "Teléfono: ${cliente.telefono}"
        holder.txtCorreo.text = "Correo: ${cliente.correo}"
        holder.itemView.findViewById<View>(R.id.btnEditar1).setOnClickListener {
            Toast.makeText(holder.itemView.context, "Editar Cliente ${cliente.id_cliente}", Toast.LENGTH_SHORT).show()
            onEditarClick(cliente)
        }
        holder.itemView.findViewById<View>(R.id.btnEliminar1).setOnClickListener {
            Toast.makeText(holder.itemView.context, "Eliminar Cliente ${cliente.id_cliente}", Toast.LENGTH_SHORT).show()
            onEliminarClick(cliente)
        }
        holder.itemView.setOnClickListener { onItemClick(cliente) }
    }

    fun actualizarLista(clientes: List<Cliente>) {
        listaClientes = clientes
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = listaClientes.size

}
