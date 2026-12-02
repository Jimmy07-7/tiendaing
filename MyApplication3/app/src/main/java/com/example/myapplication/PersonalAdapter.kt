package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PersonalAdapter(
    private val listaPersonal: ArrayList<Personal>
) : RecyclerView.Adapter<PersonalAdapter.PersonalViewHolder>() {

    class PersonalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtNombre: TextView = itemView.findViewById(R.id.txtNombre)
        val txtDireccion: TextView = itemView.findViewById(R.id.txtDireccion)
        val txtTelefono: TextView = itemView.findViewById(R.id.txtTelefono)
        val txtCorreo: TextView = itemView.findViewById(R.id.txtCorreo)
        val txtUsuario: TextView = itemView.findViewById(R.id.txtUsuario)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PersonalViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_personal, parent, false
        )
        return PersonalViewHolder(view)
    }

    override fun onBindViewHolder(holder: PersonalViewHolder, position: Int) {
        val personal = listaPersonal[position]
        holder.txtNombre.text = personal.nombre
        holder.txtDireccion.text = personal.direccion
        holder.txtTelefono.text = personal.telefono
        holder.txtCorreo.text = personal.correo
        holder.txtUsuario.text = personal.usuario
    }

    override fun getItemCount(): Int {
        return listaPersonal.size
    }
}
