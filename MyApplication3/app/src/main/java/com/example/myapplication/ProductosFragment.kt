package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** Catálogo de productos: buscar, filtrar por categoría, crear, editar y eliminar. */
class ProductosFragment : Fragment(R.layout.fragment_productos) {

    private lateinit var db: DatabaseHelper
    private lateinit var rv: RecyclerView
    private lateinit var tvVacio: TextView
    private lateinit var llChips: LinearLayout
    private lateinit var etBuscar: EditText
    private var categoriaSeleccionada = "" // "" = Todos

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper.getInstance(requireContext())

        rv = view.findViewById(R.id.rvProductos)
        tvVacio = view.findViewById(R.id.tvVacioProductos)
        llChips = view.findViewById(R.id.llChips)
        etBuscar = view.findViewById(R.id.etBuscar)
        rv.layoutManager = LinearLayoutManager(requireContext())

        etBuscar.doAfterTextChanged { cargar() }

        view.findViewById<View>(R.id.btnNuevoProducto).setOnClickListener {
            (requireActivity() as MenuPrincipal).abrirSubpantalla(agregar.nuevaInstancia(0))
        }

        armarChips()
        cargar()
    }

    private fun armarChips() {
        llChips.removeAllViews()
        agregarChip("Todos", "")
        for (categoria in db.obtenerCategorias()) agregarChip(categoria.nombre, categoria.nombre)
    }

    private fun agregarChip(texto: String, valor: String) {
        val ctx = requireContext()
        val chip = TextView(ctx)
        chip.text = texto
        chip.textSize = 12f
        chip.setPadding(Ui.dp(ctx, 16), Ui.dp(ctx, 6), Ui.dp(ctx, 16), Ui.dp(ctx, 6))
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.marginEnd = Ui.dp(ctx, 8)
        chip.layoutParams = params
        Ui.estiloChip(chip, valor == categoriaSeleccionada)
        chip.setOnClickListener {
            categoriaSeleccionada = valor
            armarChips()
            cargar()
        }
        llChips.addView(chip)
    }

    private fun cargar() {
        val lista = db.obtenerProductos(etBuscar.text.toString().trim(), categoriaSeleccionada)
        rv.adapter = ProductoAdapter(
            lista,
            onEditar = { producto ->
                (requireActivity() as MenuPrincipal).abrirSubpantalla(agregar.nuevaInstancia(producto.id_producto))
            },
            onEliminar = { producto ->
                Dialogos.confirmar(
                    requireContext(), "Eliminar producto",
                    "¿Eliminar \"${producto.nombre}\" y todos sus lotes?", "Eliminar"
                ) {
                    if (db.eliminarProducto(producto.id_producto)) {
                        Ui.toast(requireContext(), "Producto eliminado")
                    } else {
                        Ui.toast(requireContext(), "No se pudo eliminar")
                    }
                    cargar()
                }
            }
        )
        tvVacio.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
    }
}
