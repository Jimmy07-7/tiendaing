package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment

private const val ARG_ID_PRODUCTO = "id_producto"

/** Formulario para crear un producto nuevo o editar uno existente (id_producto > 0). */
class agregar : Fragment(R.layout.fragment_agregar) {

    private var idProducto = 0
    private var idCategoria = 0
    private var idProveedor = 0

    private lateinit var db: DatabaseHelper
    private lateinit var tvCategoria: TextView
    private lateinit var tvProveedor: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        idProducto = arguments?.getInt(ARG_ID_PRODUCTO, 0) ?: 0
        idCategoria = savedInstanceState?.getInt("idCategoria", 0) ?: 0
        idProveedor = savedInstanceState?.getInt("idProveedor", 0) ?: 0
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("idCategoria", idCategoria)
        outState.putInt("idProveedor", idProveedor)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()
        db = DatabaseHelper.getInstance(ctx)

        val etCodigo = view.findViewById<EditText>(R.id.etCodigoBarras)
        val etNombre = view.findViewById<EditText>(R.id.etNombre)
        val etPrecio = view.findViewById<EditText>(R.id.etPrecio)
        val etStockMin = view.findViewById<EditText>(R.id.etStock)
        tvCategoria = view.findViewById(R.id.tvCategoriaSeleccionada)
        tvProveedor = view.findViewById(R.id.tvProveedorSeleccionado)

        // Modo edición: rellena el formulario con los datos del producto
        if (idProducto > 0 && savedInstanceState == null) {
            val producto = db.obtenerProducto(idProducto)
            if (producto != null) {
                etCodigo.setText(producto.codigo_barras)
                etNombre.setText(producto.nombre)
                etPrecio.setText(producto.precio.toString())
                etStockMin.setText(producto.stock_minimo.toString())
                idCategoria = producto.id_categoria
                idProveedor = producto.id_proveedor
            }
        }
        if (idProducto > 0) {
            view.findViewById<TextView>(R.id.tvTituloFormulario).text = "Editar producto"
            view.findViewById<Button>(R.id.btnGuardar).text = "Guardar cambios"
        }
        refrescarSeleccion()

        view.findViewById<View>(R.id.tvEscanear).setOnClickListener {
            Ui.toast(ctx, "El escáner no está disponible: escribe el código de barras")
        }
        view.findViewById<View>(R.id.btnSeleccionarCategoria).setOnClickListener { elegirCategoria() }
        view.findViewById<View>(R.id.btnSeleccionarProveedor).setOnClickListener { elegirProveedor() }
        view.findViewById<View>(R.id.btnCancelar).setOnClickListener { parentFragmentManager.popBackStack() }

        view.findViewById<View>(R.id.btnGuardar).setOnClickListener {
            val codigo = etCodigo.text.toString().trim()
            val nombre = etNombre.text.toString().trim()
            val precio = etPrecio.text.toString().trim().toDoubleOrNull()
            val textoMinimo = etStockMin.text.toString().trim()
            val minimo = if (textoMinimo.isEmpty()) 0 else textoMinimo.toIntOrNull()

            if (nombre.isEmpty()) {
                Ui.toast(ctx, "Escribe el nombre del producto")
            } else if (precio == null || precio <= 0.0) {
                Ui.toast(ctx, "Escribe un precio válido")
            } else if (minimo == null || minimo < 0) {
                Ui.toast(ctx, "El stock mínimo no es válido")
            } else if (codigo.isNotEmpty() && db.existeCodigoBarras(codigo, idProducto)) {
                Ui.toast(ctx, "Ya existe un producto con ese código de barras")
            } else {
                val ok = if (idProducto > 0) {
                    db.actualizarProducto(idProducto, codigo, nombre, precio, minimo, idCategoria, idProveedor)
                } else {
                    db.insertarProducto(codigo, nombre, precio, minimo, idCategoria, idProveedor)
                }
                if (ok) {
                    Ui.toast(ctx, if (idProducto > 0) "Producto actualizado" else "Producto guardado")
                    parentFragmentManager.popBackStack()
                } else {
                    Ui.toast(ctx, "No se pudo guardar el producto")
                }
            }
        }
    }

    private fun refrescarSeleccion() {
        val categoria = db.obtenerCategorias().firstOrNull { it.id == idCategoria }
        tvCategoria.text = categoria?.nombre ?: "Selecciona una"
        tvCategoria.setTextColor(if (categoria != null) 0xFF333333.toInt() else 0xFF9E9E9E.toInt())

        val proveedor = db.obtenerProveedores().firstOrNull { it.id == idProveedor }
        tvProveedor.text = proveedor?.nombre ?: "Selecciona uno"
        tvProveedor.setTextColor(if (proveedor != null) 0xFF333333.toInt() else 0xFF9E9E9E.toInt())
    }

    private fun elegirCategoria() {
        val ctx = requireContext()
        val categorias = db.obtenerCategorias()
        val opciones = listOf("Sin categoría") + categorias.map { it.nombre }
        AlertDialog.Builder(ctx)
            .setTitle("Categoría")
            .setItems(opciones.toTypedArray<CharSequence>()) { _, posicion ->
                idCategoria = if (posicion == 0) 0 else categorias[posicion - 1].id
                refrescarSeleccion()
            }
            .setNeutralButton("Nueva categoría") { _, _ ->
                Dialogos.nuevaCategoria(ctx, db) { refrescarSeleccion() }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun elegirProveedor() {
        val ctx = requireContext()
        val proveedores = db.obtenerProveedores()
        val opciones = listOf("Sin proveedor") + proveedores.map { it.nombre }
        AlertDialog.Builder(ctx)
            .setTitle("Proveedor")
            .setItems(opciones.toTypedArray<CharSequence>()) { _, posicion ->
                idProveedor = if (posicion == 0) 0 else proveedores[posicion - 1].id
                refrescarSeleccion()
            }
            .setNeutralButton("Nuevo proveedor") { _, _ ->
                Dialogos.nuevoProveedor(ctx, db) { refrescarSeleccion() }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    companion object {
        /** idProducto = 0 -> producto nuevo; > 0 -> editar ese producto. */
        fun nuevaInstancia(idProducto: Int): agregar =
            agregar().apply {
                arguments = Bundle().apply { putInt(ARG_ID_PRODUCTO, idProducto) }
            }
    }
}
