package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProductoAdapter(
    private val listaProductos: ArrayList<Producto>,
    private val onEditar: (Producto) -> Unit,
    private val onEliminar: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder>() {

    class ProductoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtNombre: TextView = itemView.findViewById(R.id.txtNombreProducto)
        val txtDetalle: TextView = itemView.findViewById(R.id.txtDetalleProducto)
        val txtPrecio: TextView = itemView.findViewById(R.id.txtPrecioProducto)
        val txtStock: TextView = itemView.findViewById(R.id.txtStockProducto)
        val btnEliminar: Button = itemView.findViewById(R.id.btnEliminar)
        val btnEditar: Button = itemView.findViewById(R.id.btnEditar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_producto, parent, false
        )
        return ProductoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        val producto = listaProductos[position]
        holder.txtNombre.text = producto.nombre

        val detalle = listOf(producto.codigo_barras, producto.categoria)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
        holder.txtDetalle.text = detalle.ifEmpty { "Sin código ni categoría" }

        holder.txtPrecio.text = "Precio: ${Formato.moneda(producto.precio)}"
        holder.txtStock.text = "Existencia: ${producto.stock}"

        // En naranja cuando el stock actual está por debajo del mínimo
        val bajo = producto.stock < producto.stock_minimo
        holder.txtStock.setTextColor(if (bajo) 0xFFD84315.toInt() else 0xFF757575.toInt())

        holder.btnEditar.setOnClickListener { onEditar(producto) }
        holder.btnEliminar.setOnClickListener { onEliminar(producto) }
    }

    override fun getItemCount(): Int {
        return listaProductos.size
    }
}
