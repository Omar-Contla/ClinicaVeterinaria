package com.example.clinicaveterinaria

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ClientesAdapter(
    private var listaClientes: List<Cliente>,
) : RecyclerView.Adapter<ClientesAdapter.ClienteViewHolder>() {

    class ClienteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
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

        holder.txtNombreCliente.text = cliente.nombre
        holder.txtDireccion.text = cliente.direccion
        holder.txtTelefono.text = cliente.telefono
        holder.txtCorreo.text = cliente.correo
    }

    override fun getItemCount(): Int = listaClientes.size

}
