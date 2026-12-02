package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LoteAdapter(
    private val listaLotes: ArrayList<Lote>
) : RecyclerView.Adapter<LoteAdapter.LoteViewHolder>() {

    class LoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtNombreProducto: TextView = itemView.findViewById(R.id.txtNombreProductoLote)
        val txtDetalle: TextView = itemView.findViewById(R.id.txtDetalleLote)
        val txtDiasRestantes: TextView = itemView.findViewById(R.id.txtDiasRestantes)
        val txtStock: TextView = itemView.findViewById(R.id.txtStockLote)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_lote, parent, false
        )
        return LoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: LoteViewHolder, position: Int) {
        val lote = listaLotes[position]
        holder.txtNombreProducto.text = lote.nombre_producto
        holder.txtDetalle.text = "Lote ${lote.id_lote} · vence\n${Formato.fechaCorta(lote.fecha_vencimiento)}"
        holder.txtStock.text = "${lote.stock_actual} de ${lote.stock_total}"

        val dias = lote.dias_restantes
        holder.txtDiasRestantes.text = when {
            dias < 0 -> "Vencido"
            dias == 1 -> "1 día"
            else -> "$dias días"
        }
        // Rojo = vencido, naranja = por vencer, gris = normal
        when {
            dias < 0 -> {
                holder.txtDiasRestantes.setBackgroundColor(0xFFFFCDD2.toInt())
                holder.txtDiasRestantes.setTextColor(0xFFB71C1C.toInt())
            }
            dias <= DatabaseHelper.DIAS_POR_VENCER -> {
                holder.txtDiasRestantes.setBackgroundColor(0xFFFFCCBC.toInt())
                holder.txtDiasRestantes.setTextColor(0xFFD84315.toInt())
            }
            else -> {
                holder.txtDiasRestantes.setBackgroundColor(0xFFE0E0E0.toInt())
                holder.txtDiasRestantes.setTextColor(0xFF757575.toInt())
            }
        }
    }

    override fun getItemCount(): Int {
        return listaLotes.size
    }
}
