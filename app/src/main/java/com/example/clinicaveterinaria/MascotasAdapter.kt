package com.example.clinicaveterinaria

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class MascotasAdapter(
    private var listaMascotas: List<Mascota>,
    private val onEditarClick: ((Mascota) -> Unit)? = null,
    private val onEliminarClick: ((Mascota) -> Unit)? = null,
    private val onItemClick: ((Mascota) -> Unit)? = null
) : RecyclerView.Adapter<MascotasAdapter.MascotaViewHolder>() {

    class MascotaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtIdMascota: TextView = view.findViewById(R.id.txtIdMascota)
        val txtClienteMascota: TextView = view.findViewById(R.id.txtClienteMascota)
        val txtSexoMascota: TextView = view.findViewById(R.id.txtSexoMascota)
        val txtEsterilizadoMascota: TextView = view.findViewById(R.id.txtEsterilizadoMascota)
        val txtNombreMascota: TextView? = view.findViewById(R.id.txtNombreMascota)
        val txtEspecie: TextView? = view.findViewById(R.id.txtEspecie)
        val txtRaza: TextView? = view.findViewById(R.id.txtRaza)
        val txtFechaNacimiento: TextView? = view.findViewById(R.id.txtFechaNacimiento)
        val txtColor: TextView? = view.findViewById(R.id.txtColor)
        val txtChip: TextView? = view.findViewById(R.id.txtChip)
        val btnEditar: Button? = view.findViewById(R.id.btnEditar)
        val btnEliminar: Button? = view.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MascotaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mascota, parent, false)
        return MascotaViewHolder(view)
    }

    override fun onBindViewHolder(holder: MascotaViewHolder, position: Int) {
        val mascota = listaMascotas[position]

        holder.txtIdMascota.text = "ID mascota: ${mascota.id_mascota}"
        holder.txtClienteMascota.text = "ID cliente: ${mascota.id_cliente}"
        holder.txtSexoMascota.text = "Sexo: ${mascota.sexo}"
        holder.txtEsterilizadoMascota.text = "Esterilizado: ${mascota.esterilizado}"
        holder.txtNombreMascota?.text = mascota.nombre
        holder.txtEspecie?.text = "Especie: ${mascota.especie}"
        holder.txtRaza?.text = "Raza: ${mascota.raza}"
        holder.txtFechaNacimiento?.text = "Fecha de nacimiento: ${mascota.fecha_nacimiento}"
        holder.txtColor?.text = "Color: ${mascota.color}"
        holder.txtChip?.text = "Chip: ${mascota.chip}"

        holder.btnEditar?.setOnClickListener {
            Toast.makeText(holder.itemView.context, "Editar Mascota"+mascota.id_mascota, Toast.LENGTH_SHORT).show()
            onEditarClick?.invoke(mascota) }
        holder.btnEliminar?.setOnClickListener{
            Toast.makeText(holder.itemView.context, "Eliminar Mascota"+mascota.id_mascota, Toast.LENGTH_SHORT).show()
            onEliminarClick?.invoke(mascota) }
        holder.itemView.setOnClickListener { onItemClick?.invoke(mascota) }
    }

    override fun getItemCount(): Int = listaMascotas.size

    fun actualizarLista(nuevaLista: List<Mascota>) {
        listaMascotas = nuevaLista
        notifyDataSetChanged()
    }
}
