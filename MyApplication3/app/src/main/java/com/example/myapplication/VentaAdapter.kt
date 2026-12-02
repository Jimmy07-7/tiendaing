package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class VentaAdapter(
    private val listaVentas: ArrayList<Venta>,
    private val onClick: (Venta) -> Unit = {}
) : RecyclerView.Adapter<VentaAdapter.VentaViewHolder>() {

    class VentaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtIdVenta: TextView = itemView.findViewById(R.id.txtIdVenta)
        val txtDetalle: TextView = itemView.findViewById(R.id.txtDetalleVenta)
        val txtTotal: TextView = itemView.findViewById(R.id.txtTotalVenta)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VentaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_venta, parent, false
        )
        return VentaViewHolder(view)
    }

    override fun onBindViewHolder(holder: VentaViewHolder, position: Int) {
        val venta = listaVentas[position]
        holder.txtIdVenta.text = "Venta #${venta.id_venta}"
        holder.txtDetalle.text = "${Formato.fechaHora(venta.fecha)} · ${venta.metodo_pago}"
        holder.txtTotal.text = Formato.moneda(venta.total)
        holder.itemView.setOnClickListener { onClick(venta) }
    }

    override fun getItemCount(): Int {
        return listaVentas.size
    }
}
