package com.example.myapplication

import android.app.DatePickerDialog
import android.content.Context
import android.text.InputType
import android.util.Patterns
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import java.util.Calendar
import java.util.Locale

/** Cuadros de diálogo de la app (formularios pequeños y listas con acciones). */
object Dialogos {

    private const val TEXTO = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES

    // ------------------------------------------------------------------
    // Piezas reutilizables
    // ------------------------------------------------------------------

    private fun contenedor(ctx: Context, vararg vistas: View): LinearLayout {
        val layout = LinearLayout(ctx)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(Ui.dp(ctx, 20), Ui.dp(ctx, 8), Ui.dp(ctx, 20), 0)
        for (v in vistas) layout.addView(v)
        return layout
    }

    private fun campo(ctx: Context, hint: String, tipo: Int = TEXTO): EditText {
        val et = EditText(ctx)
        et.hint = hint
        et.inputType = tipo
        return et
    }

    private fun etiqueta(ctx: Context, texto: String): TextView {
        val tv = TextView(ctx)
        tv.text = texto
        tv.textSize = 12f
        tv.setPadding(0, Ui.dp(ctx, 8), 0, 0)
        return tv
    }

    /** Muestra un formulario; el diálogo solo se cierra cuando [onOk] devuelve true. */
    private fun mostrar(
        ctx: Context, titulo: String, vista: View, textoOk: String, onOk: () -> Boolean
    ) {
        val dialog = AlertDialog.Builder(ctx)
            .setTitle(titulo)
            .setView(vista)
            .setPositiveButton(textoOk, null)
            .setNegativeButton("Cancelar", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                if (onOk()) dialog.dismiss()
            }
        }
        dialog.show()
    }

    fun confirmar(ctx: Context, titulo: String, mensaje: String, textoOk: String, onOk: () -> Unit) {
        AlertDialog.Builder(ctx)
            .setTitle(titulo)
            .setMessage(mensaje)
            .setPositiveButton(textoOk) { _, _ -> onOk() }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun lista(ctx: Context, items: List<String>): ArrayAdapter<String> =
        ArrayAdapter(ctx, android.R.layout.simple_list_item_1, items)

    // ------------------------------------------------------------------
    // CRUD de Categorías
    // ------------------------------------------------------------------

    /** Lista de categorías: tocar una permite editarla o eliminarla; "Agregar" crea una nueva. */
    fun listaCategorias(ctx: Context, db: DatabaseHelper, alCambiar: () -> Unit = {}) {
        val categorias = db.obtenerCategorias()
        val builder = AlertDialog.Builder(ctx)
            .setTitle("Categorías")
            .setPositiveButton("Agregar") { _, _ ->
                nuevaCategoria(ctx, db) {
                    alCambiar()
                    listaCategorias(ctx, db, alCambiar)
                }
            }
            .setNegativeButton("Cerrar", null)
        if (categorias.isEmpty()) {
            builder.setMessage("Aún no hay categorías registradas.")
        } else {
            builder.setAdapter(lista(ctx, categorias.map { it.nombre })) { _, posicion ->
                opcionesCategoria(ctx, db, categorias[posicion], alCambiar)
            }
        }
        builder.show()
    }

    private fun opcionesCategoria(ctx: Context, db: DatabaseHelper, categoria: Categoria, alCambiar: () -> Unit) {
        val volver = {
            alCambiar()
            listaCategorias(ctx, db, alCambiar)
        }
        AlertDialog.Builder(ctx)
            .setTitle(categoria.nombre)
            .setAdapter(lista(ctx, listOf("Editar", "Eliminar"))) { _, opcion ->
                if (opcion == 0) {
                    editarCategoria(ctx, db, categoria, volver)
                } else {
                    val usados = db.contarProductosDeCategoria(categoria.id)
                    val aviso = if (usados > 0) {
                        "${Formato.plural(usados, "producto usa", "productos usan")} esta categoría y " +
                            "quedarán sin categoría."
                    } else {
                        "Se eliminará la categoría."
                    }
                    confirmar(ctx, "Eliminar \"${categoria.nombre}\"", aviso, "Eliminar") {
                        if (db.eliminarCategoria(categoria.id)) {
                            Ui.toast(ctx, "Categoría eliminada")
                        } else {
                            Ui.toast(ctx, "No se pudo eliminar")
                        }
                        volver()
                    }
                }
            }
            .setNegativeButton("Volver") { _, _ -> listaCategorias(ctx, db, alCambiar) }
            .show()
    }

    fun nuevaCategoria(ctx: Context, db: DatabaseHelper, alGuardar: () -> Unit) {
        val et = campo(ctx, "Nombre de la categoría")
        mostrar(ctx, "Nueva categoría", contenedor(ctx, et), "Guardar") {
            val nombre = et.text.toString().trim()
            if (nombre.isEmpty()) {
                Ui.toast(ctx, "Escribe un nombre")
                false
            } else if (!db.insertarCategoria(nombre)) {
                Ui.toast(ctx, "Esa categoría ya existe")
                false
            } else {
                alGuardar()
                true
            }
        }
    }

    private fun editarCategoria(ctx: Context, db: DatabaseHelper, categoria: Categoria, alGuardar: () -> Unit) {
        val et = campo(ctx, "Nombre de la categoría")
        et.setText(categoria.nombre)
        mostrar(ctx, "Editar categoría", contenedor(ctx, et), "Guardar") {
            val nombre = et.text.toString().trim()
            if (nombre.isEmpty()) {
                Ui.toast(ctx, "Escribe un nombre")
                false
            } else if (!db.actualizarCategoria(categoria.id, nombre)) {
                Ui.toast(ctx, "Ese nombre ya existe")
                false
            } else {
                alGuardar()
                true
            }
        }
    }

    // ------------------------------------------------------------------
    // Proveedores y resurtir
    // ------------------------------------------------------------------

    fun listaProveedores(ctx: Context, db: DatabaseHelper) {
        val proveedores = db.obtenerProveedores()
        val builder = AlertDialog.Builder(ctx)
            .setTitle("Proveedores")
            .setPositiveButton("Agregar") { _, _ ->
                nuevoProveedor(ctx, db) { listaProveedores(ctx, db) }
            }
            .setNegativeButton("Cerrar", null)
        if (proveedores.isEmpty()) {
            builder.setMessage("Aún no hay proveedores registrados.")
        } else {
            val textos = proveedores.map { if (it.telefono.isBlank()) it.nombre else "${it.nombre} · ${it.telefono}" }
            builder.setAdapter(lista(ctx, textos), null)
        }
        builder.show()
    }

    fun nuevoProveedor(ctx: Context, db: DatabaseHelper, alGuardar: () -> Unit) {
        val etNombre = campo(ctx, "Nombre del proveedor")
        val etTelefono = campo(ctx, "Teléfono (opcional)", InputType.TYPE_CLASS_PHONE)
        mostrar(ctx, "Nuevo proveedor", contenedor(ctx, etNombre, etTelefono), "Guardar") {
            val nombre = etNombre.text.toString().trim()
            if (nombre.isEmpty()) {
                Ui.toast(ctx, "Escribe un nombre")
                false
            } else if (!db.insertarProveedor(nombre, etTelefono.text.toString().trim())) {
                Ui.toast(ctx, "Ese proveedor ya existe")
                false
            } else {
                alGuardar()
                true
            }
        }
    }

    /** Productos con existencias por debajo del mínimo. */
    fun resurtir(ctx: Context, db: DatabaseHelper) {
        val bajos = db.obtenerProductos().filter { it.stock < it.stock_minimo }
        val builder = AlertDialog.Builder(ctx).setTitle("Resurtir").setNegativeButton("Cerrar", null)
        if (bajos.isEmpty()) {
            builder.setMessage("Todos los productos están por encima de su stock mínimo.")
        } else {
            val textos = bajos.map {
                val prov = if (it.proveedor.isBlank()) "" else "\nProveedor: ${it.proveedor}"
                "${it.nombre}\nExistencia ${it.stock} · mínimo ${it.stock_minimo} · faltan ${it.stock_minimo - it.stock}$prov"
            }
            builder.setAdapter(lista(ctx, textos), null)
        }
        builder.show()
    }

    // ------------------------------------------------------------------
    // Clientes
    // ------------------------------------------------------------------

    /** [cliente] null = nuevo cliente; si no, edita el existente. */
    fun formularioCliente(ctx: Context, db: DatabaseHelper, cliente: Cliente?, alGuardar: () -> Unit) {
        val etNombre = campo(ctx, "Nombre")
        val etDireccion = campo(ctx, "Dirección")
        val etTelefono = campo(ctx, "Teléfono", InputType.TYPE_CLASS_PHONE)
        val etCorreo = campo(ctx, "Correo (opcional)", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        if (cliente != null) {
            etNombre.setText(cliente.nombre)
            etDireccion.setText(cliente.direccion)
            etTelefono.setText(cliente.telefono)
            etCorreo.setText(cliente.correo)
        }
        val titulo = if (cliente == null) "Nuevo cliente" else "Editar cliente"
        mostrar(ctx, titulo, contenedor(ctx, etNombre, etDireccion, etTelefono, etCorreo), "Guardar") {
            val nombre = etNombre.text.toString().trim()
            val direccion = etDireccion.text.toString().trim()
            val telefono = etTelefono.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            if (nombre.isEmpty()) {
                Ui.toast(ctx, "Escribe el nombre del cliente")
                false
            } else if (correo.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                Ui.toast(ctx, "El correo no es válido")
                false
            } else {
                val ok = if (cliente == null) {
                    db.insertarCliente(nombre, direccion, telefono, correo)
                } else {
                    db.actualizarCliente(cliente.id_cliente, nombre, direccion, telefono, correo)
                }
                if (ok) {
                    alGuardar()
                } else {
                    Ui.toast(ctx, "No se pudo guardar")
                }
                ok
            }
        }
    }

    // ------------------------------------------------------------------
    // Lotes
    // ------------------------------------------------------------------

    fun registrarLote(ctx: Context, db: DatabaseHelper, alGuardar: () -> Unit) {
        val productos = db.obtenerProductos()
        if (productos.isEmpty()) {
            Ui.toast(ctx, "Primero registra un producto")
            return
        }
        val spProducto = Spinner(ctx)
        spProducto.adapter = ArrayAdapter(
            ctx, android.R.layout.simple_spinner_dropdown_item, productos.map { it.nombre }
        )
        val etCodigo = campo(
            ctx, "Código de lote (ej. L-2310)",
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
        )
        val etCantidad = campo(ctx, "Cantidad de piezas", InputType.TYPE_CLASS_NUMBER)
        val btnFecha = Button(ctx)
        btnFecha.text = "Elegir fecha de vencimiento"
        var fechaIso: String? = null
        btnFecha.setOnClickListener {
            val hoy = Calendar.getInstance()
            DatePickerDialog(
                ctx,
                { _, anio, mes, dia ->
                    val iso = String.format(Locale.US, "%04d-%02d-%02d", anio, mes + 1, dia)
                    fechaIso = iso
                    btnFecha.text = "Vence: " + Formato.fechaCorta(iso)
                },
                hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH), hoy.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        val vista = contenedor(ctx, etiqueta(ctx, "Producto"), spProducto, etCodigo, btnFecha, etCantidad)
        mostrar(ctx, "Registrar lote", vista, "Guardar") {
            val codigo = etCodigo.text.toString().trim()
            val cantidad = etCantidad.text.toString().trim().toIntOrNull() ?: 0
            val fecha = fechaIso
            if (codigo.isEmpty()) {
                Ui.toast(ctx, "Escribe el código del lote")
                false
            } else if (fecha == null) {
                Ui.toast(ctx, "Elige la fecha de vencimiento")
                false
            } else if (cantidad <= 0) {
                Ui.toast(ctx, "La cantidad debe ser mayor a 0")
                false
            } else {
                val producto = productos[spProducto.selectedItemPosition]
                val ok = db.insertarLote(codigo, producto.id_producto, fecha, cantidad)
                if (ok) {
                    Ui.toast(ctx, "Lote registrado")
                    alGuardar()
                } else {
                    Ui.toast(ctx, "No se pudo guardar el lote")
                }
                ok
            }
        }
    }

    // ------------------------------------------------------------------
    // CRUD de Ventas
    // ------------------------------------------------------------------

    /** Crear: registra una venta y descuenta stock por PEPS. */
    fun nuevaVenta(ctx: Context, db: DatabaseHelper, alGuardar: () -> Unit) {
        val disponibles = db.obtenerProductos().filter { it.stock > 0 }
        if (disponibles.isEmpty()) {
            Ui.toast(ctx, "No hay productos con existencias para vender")
            return
        }
        val spProducto = Spinner(ctx)
        spProducto.adapter = ArrayAdapter(
            ctx, android.R.layout.simple_spinner_dropdown_item,
            disponibles.map { "${it.nombre} · ${Formato.moneda(it.precio)} · ${it.stock} pzas" }
        )
        val etCantidad = campo(ctx, "Cantidad", InputType.TYPE_CLASS_NUMBER)
        etCantidad.setText("1")
        val spPago = Spinner(ctx)
        spPago.adapter = ArrayAdapter(
            ctx, android.R.layout.simple_spinner_dropdown_item, DatabaseHelper.METODOS_PAGO.toList()
        )
        val vista = contenedor(
            ctx, etiqueta(ctx, "Producto"), spProducto, etCantidad, etiqueta(ctx, "Método de pago"), spPago
        )
        mostrar(ctx, "Nueva venta", vista, "Registrar") {
            val cantidad = etCantidad.text.toString().trim().toIntOrNull() ?: 0
            if (cantidad <= 0) {
                Ui.toast(ctx, "La cantidad debe ser mayor a 0")
                false
            } else {
                val producto = disponibles[spProducto.selectedItemPosition]
                val metodo = DatabaseHelper.METODOS_PAGO[spPago.selectedItemPosition]
                val error = db.registrarVenta(
                    producto.id_producto, cantidad, metodo, SessionManager.usuario(ctx) ?: ""
                )
                if (error != null) {
                    Ui.toast(ctx, error)
                    false
                } else {
                    Ui.toast(ctx, "Venta registrada: ${Formato.moneda(producto.precio * cantidad)}")
                    alGuardar()
                    true
                }
            }
        }
    }

    /** Leer / Actualizar / Eliminar: opciones al tocar una venta de la lista. */
    fun opcionesVenta(ctx: Context, db: DatabaseHelper, venta: Venta, alCambiar: () -> Unit) {
        AlertDialog.Builder(ctx)
            .setTitle("Venta #${venta.id_venta}")
            .setAdapter(lista(ctx, listOf("Ver detalle", "Cambiar método de pago", "Eliminar venta"))) { _, opcion ->
                when (opcion) {
                    0 -> detalleVenta(ctx, db, venta)
                    1 -> cambiarMetodoPago(ctx, db, venta, alCambiar)
                    else -> confirmar(
                        ctx, "Eliminar venta #${venta.id_venta}",
                        "Se anulará la venta y las piezas regresarán a sus lotes.", "Eliminar"
                    ) {
                        if (db.eliminarVenta(venta.id_venta)) {
                            Ui.toast(ctx, "Venta eliminada")
                            alCambiar()
                        } else {
                            Ui.toast(ctx, "No se pudo eliminar")
                        }
                    }
                }
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    private fun detalleVenta(ctx: Context, db: DatabaseHelper, venta: Venta) {
        val lineas = db.obtenerDetalleVenta(venta.id_venta)
        val texto = (if (lineas.isEmpty()) "Sin detalle registrado" else lineas.joinToString("\n")) +
            "\n\nTotal: ${Formato.moneda(venta.total)}" +
            "\nPago: ${venta.metodo_pago}" +
            "\nFecha: ${Formato.fechaHora(venta.fecha)}"
        AlertDialog.Builder(ctx)
            .setTitle("Venta #${venta.id_venta}")
            .setMessage(texto)
            .setPositiveButton("Cerrar", null)
            .show()
    }

    private fun cambiarMetodoPago(ctx: Context, db: DatabaseHelper, venta: Venta, alCambiar: () -> Unit) {
        val metodos = DatabaseHelper.METODOS_PAGO
        var elegido = metodos.indexOf(venta.metodo_pago).coerceAtLeast(0)
        AlertDialog.Builder(ctx)
            .setTitle("Método de pago")
            .setSingleChoiceItems(arrayOf<CharSequence>(*metodos), elegido) { _, posicion -> elegido = posicion }
            .setPositiveButton("Guardar") { _, _ ->
                if (db.actualizarMetodoPago(venta.id_venta, metodos[elegido])) {
                    Ui.toast(ctx, "Método de pago actualizado")
                    alCambiar()
                } else {
                    Ui.toast(ctx, "No se pudo actualizar")
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
