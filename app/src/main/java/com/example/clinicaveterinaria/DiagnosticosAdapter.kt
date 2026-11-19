package com.example.clinicaveterinaria

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class DiagnosticosAdapter(
    private var diagnosticos: List<Diagnostico>,
    private val onEditarClick: (Diagnostico) -> Unit,
    private val onEliminarClick: (Diagnostico) -> Unit
) : RecyclerView.Adapter<DiagnosticosAdapter.DiagnosticoViewHolder>() {

    class DiagnosticoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val id: TextView = view.findViewById(R.id.txtIdDiagnostico)
        val titulo: TextView = view.findViewById(R.id.txtTituloDiagnostico)
        val paciente: TextView = view.findViewById(R.id.txtPaciente)
        val sintomas: TextView = view.findViewById(R.id.txtSintomas)
        val temperatura: TextView = view.findViewById(R.id.txtTemperaturaDiagnostico)
        val peso: TextView = view.findViewById(R.id.txtPesoDiagnostico)
        val gravedad: TextView = view.findViewById(R.id.txtGravedadDiagnostico)
        val fecha: TextView = view.findViewById(R.id.txtFechaDiagnostico)
        val tratamiento: TextView = view.findViewById(R.id.txtTratamiento)
        val editar: View = view.findViewById(R.id.btnEditar)
        val eliminar: View = view.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DiagnosticoViewHolder {
        return DiagnosticoViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_diagnostico, parent, false))
    }

    override fun onBindViewHolder(holder: DiagnosticoViewHolder, position: Int) {
        val diagnostico = diagnosticos[position]
        holder.id.text = "ID diagnóstico: ${diagnostico.id_diagnostico}"
        holder.titulo.text = "Tipo: ${diagnostico.tipo}"
        holder.paciente.text = "ID mascota: ${diagnostico.id_mascota}"
        holder.sintomas.text = "Síntomas: ${diagnostico.sintomas}"
        holder.temperatura.text = "Temperatura: ${diagnostico.temperatura}"
        holder.peso.text = "Peso: ${diagnostico.peso}"
        holder.gravedad.text = "Gravedad: ${diagnostico.gravedad}"
        holder.fecha.text = "Fecha: ${diagnostico.fecha}"
        holder.tratamiento.visibility = View.VISIBLE
        holder.tratamiento.text = "Diagnóstico: ${diagnostico.diagnostico}\nPersonal: ${diagnostico.id_personal}\nHora: ${diagnostico.hora}\nEstado: ${diagnostico.estado}"
        holder.editar.setOnClickListener {
            Toast.makeText(holder.itemView.context, "Editar Diagnóstico ${diagnostico.id_diagnostico}", Toast.LENGTH_SHORT).show()
            onEditarClick(diagnostico)
        }
        holder.eliminar.setOnClickListener {
            Toast.makeText(holder.itemView.context, "Eliminar Diagnóstico ${diagnostico.id_diagnostico}", Toast.LENGTH_SHORT).show()
            onEliminarClick(diagnostico)
        }
    }

    fun actualizarLista(lista: List<Diagnostico>) {
        diagnosticos = lista
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = diagnosticos.size
}
