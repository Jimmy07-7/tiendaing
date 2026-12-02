package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ClienteAdapter(
    private val listaClientes: ArrayList<Cliente>,
    private val onEditar: (Cliente) -> Unit,
    private val onEliminar: (Cliente) -> Unit
) : RecyclerView.Adapter<ClienteAdapter.ClienteViewHolder>() {

    class ClienteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtNombre: TextView = itemView.findViewById(R.id.txtNombreCliente)
        val txtDireccion: TextView = itemView.findViewById(R.id.txtDireccionCliente)
        val txtTelefono: TextView = itemView.findViewById(R.id.txtTelefonoCliente)
        val btnEliminar: Button = itemView.findViewById(R.id.btnEliminar)
        val btnEditar: Button = itemView.findViewById(R.id.btnEditar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_clientes, parent, false
        )
        return ClienteViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
        val cliente = listaClientes[position]
        holder.txtNombre.text = cliente.nombre
        holder.txtDireccion.text = cliente.direccion.ifEmpty { "Sin dirección" }
        holder.txtTelefono.text = cliente.telefono.ifEmpty { "Sin teléfono" }
        holder.btnEditar.setOnClickListener { onEditar(cliente) }
        holder.btnEliminar.setOnClickListener { onEliminar(cliente) }
    }

    override fun getItemCount(): Int {
        return listaClientes.size
    }
}
