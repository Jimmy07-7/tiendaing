package com.example.myapplication

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.security.MessageDigest
import java.security.SecureRandom

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "tienda_db"
        private const val DB_VERSION = 2

        /** Un lote se considera "por vencer" cuando le quedan esta cantidad de días o menos. */
        const val DIAS_POR_VENCER = 15

        const val PERIODO_HOY = 0
        const val PERIODO_SEMANA = 1
        const val PERIODO_MES = 2

        val METODOS_PAGO = arrayOf("Efectivo", "Tarjeta", "Transferencia")

        @Volatile
        private var instancia: DatabaseHelper? = null

        /** Una sola instancia para toda la app (evita abrir la base varias veces). */
        fun getInstance(context: Context): DatabaseHelper =
            instancia ?: synchronized(this) {
                instancia ?: DatabaseHelper(context.applicationContext).also { instancia = it }
            }
    }

    // ------------------------------------------------------------------
    // Creación y actualización de la base
    // ------------------------------------------------------------------

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE usuarios (
                id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                direccion TEXT NOT NULL,
                telefono TEXT NOT NULL UNIQUE,
                correo TEXT NOT NULL UNIQUE,
                usuario TEXT NOT NULL UNIQUE,
                contrasena TEXT NOT NULL
            )
            """.trimIndent()
        )
        crearTablasTienda(db)
        sembrarDatosDemo(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // La versión 1 solo tenía "usuarios" y guardaba la contraseña en texto plano.
            // Se conservan los usuarios ya registrados (con su contraseña ya cifrada).
            migrarContrasenasAHash(db)
            crearTablasTienda(db)
            sembrarDatosDemo(db)
        }
    }

    private fun crearTablasTienda(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE categorias (" +
                "id_categoria INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL UNIQUE)"
        )
        db.execSQL(
            "CREATE TABLE proveedores (" +
                "id_proveedor INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL UNIQUE, " +
                "telefono TEXT NOT NULL DEFAULT '')"
        )
        db.execSQL(
            "CREATE TABLE clientes (" +
                "id_cliente INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "direccion TEXT NOT NULL DEFAULT '', " +
                "telefono TEXT NOT NULL DEFAULT '', " +
                "correo TEXT NOT NULL DEFAULT '')"
        )
        db.execSQL(
            "CREATE TABLE productos (" +
                "id_producto INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "codigo_barras TEXT NOT NULL DEFAULT '', " +
                "nombre TEXT NOT NULL, " +
                "precio REAL NOT NULL, " +
                "stock_minimo INTEGER NOT NULL DEFAULT 0, " +
                "id_categoria INTEGER REFERENCES categorias(id_categoria) ON DELETE SET NULL, " +
                "id_proveedor INTEGER REFERENCES proveedores(id_proveedor) ON DELETE SET NULL)"
        )
        db.execSQL(
            "CREATE TABLE lotes (" +
                "id_lote INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "codigo_lote TEXT NOT NULL, " +
                "id_producto INTEGER NOT NULL REFERENCES productos(id_producto) ON DELETE CASCADE, " +
                "fecha_vencimiento TEXT NOT NULL, " +
                "stock_actual INTEGER NOT NULL, " +
                "stock_total INTEGER NOT NULL)"
        )
        db.execSQL(
            "CREATE TABLE ventas (" +
                "id_venta INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "fecha TEXT NOT NULL, " +
                "total REAL NOT NULL, " +
                "metodo_pago TEXT NOT NULL, " +
                "usuario TEXT NOT NULL DEFAULT '')"
        )
        db.execSQL(
            "CREATE TABLE detalle_venta (" +
                "id_detalle INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_venta INTEGER NOT NULL REFERENCES ventas(id_venta) ON DELETE CASCADE, " +
                "id_producto INTEGER, " +
                "id_lote INTEGER, " +
                "nombre_producto TEXT NOT NULL, " +
                "cantidad INTEGER NOT NULL, " +
                "precio_unitario REAL NOT NULL)"
        )
    }

    /**
     * Datos de ejemplo (los mismos productos y lotes que mostraba tu diseño) para que
     * las pantallas no se vean vacías la primera vez. Si no los quieres, borra el
     * contenido de esta función (o elimina los productos desde la app).
     */
    private fun sembrarDatosDemo(db: SQLiteDatabase) {
        val lacteos = db.insert("categorias", null, valores("nombre" to "Lácteos"))
        val abarrotes = db.insert("categorias", null, valores("nombre" to "Abarrotes"))
        val bebidas = db.insert("categorias", null, valores("nombre" to "Bebidas"))
        val proveedor = db.insert("proveedores", null, valores("nombre" to "Distribuidora general"))

        val leche = db.insert(
            "productos", null,
            valores(
                "codigo_barras" to "7501055300075", "nombre" to "Leche entera 1 L", "precio" to 27.0,
                "stock_minimo" to 12, "id_categoria" to lacteos, "id_proveedor" to proveedor
            )
        )
        val arroz = db.insert(
            "productos", null,
            valores(
                "codigo_barras" to "7501000100012", "nombre" to "Arroz Morelos 1 kg", "precio" to 24.0,
                "stock_minimo" to 10, "id_categoria" to abarrotes, "id_proveedor" to proveedor
            )
        )
        val refresco = db.insert(
            "productos", null,
            valores(
                "codigo_barras" to "7501000400043", "nombre" to "Refresco cola 600 ml", "precio" to 18.0,
                "stock_minimo" to 12, "id_categoria" to bebidas, "id_proveedor" to proveedor
            )
        )

        fun lote(codigo: String, idProducto: Long, dias: Int, actual: Int, total: Int) {
            db.insert(
                "lotes", null,
                valores(
                    "codigo_lote" to codigo, "id_producto" to idProducto,
                    "fecha_vencimiento" to Formato.isoDesdeHoy(dias),
                    "stock_actual" to actual, "stock_total" to total
                )
            )
        }
        lote("L-2310", leche, 7, 3, 12)
        lote("L-2318", leche, 27, 6, 12)
        lote("A-1105", arroz, 141, 40, 40)
        lote("R-0420", refresco, 120, 6, 24)
    }

    private fun valores(vararg pares: Pair<String, Any?>): ContentValues {
        val cv = ContentValues()
        for ((clave, valor) in pares) {
            when (valor) {
                null -> cv.putNull(clave)
                is Int -> cv.put(clave, valor)
                is Long -> cv.put(clave, valor)
                is Double -> cv.put(clave, valor)
                else -> cv.put(clave, valor.toString())
            }
        }
        return cv
    }

    // ------------------------------------------------------------------
    // Contraseñas (SHA-256 con sal aleatoria; ya no se guardan en texto plano)
    // ------------------------------------------------------------------

    private fun hex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }

    private fun hexABytes(texto: String): ByteArray =
        ByteArray(texto.length / 2) { i -> texto.substring(2 * i, 2 * i + 2).toInt(16).toByte() }

    private fun calcularHash(contrasena: String, sal: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(sal)
        return hex(md.digest(contrasena.toByteArray(Charsets.UTF_8)))
    }

    private fun crearHash(contrasena: String): String {
        val sal = ByteArray(16)
        SecureRandom().nextBytes(sal)
        return hex(sal) + ":" + calcularHash(contrasena, sal)
    }

    private fun verificarHash(contrasena: String, guardado: String): Boolean {
        val partes = guardado.split(":")
        if (partes.size != 2) return false
        val sal = try {
            hexABytes(partes[0])
        } catch (e: NumberFormatException) {
            return false
        }
        val calculado = calcularHash(contrasena, sal)
        return MessageDigest.isEqual(calculado.toByteArray(), partes[1].toByteArray())
    }

    private fun migrarContrasenasAHash(db: SQLiteDatabase) {
        val pendientes = ArrayList<Pair<Long, String>>()
        db.rawQuery("SELECT id_usuario, contrasena FROM usuarios", null).use { c ->
            while (c.moveToNext()) pendientes.add(Pair(c.getLong(0), c.getString(1) ?: ""))
        }
        for ((id, plano) in pendientes) {
            db.update(
                "usuarios", valores("contrasena" to crearHash(plano)),
                "id_usuario = ?", arrayOf(id.toString())
            )
        }
    }

    // ------------------------------------------------------------------
    // Usuarios (login, registro, recuperar contraseña, personal)
    // ------------------------------------------------------------------

    fun insertUser(
        nombre: String,
        direccion: String,
        telefono: String,
        correo: String,
        usuario: String,
        contrasena: String
    ): Boolean {
        return try {
            val resultado = writableDatabase.insert(
                "usuarios", null,
                valores(
                    "nombre" to nombre, "direccion" to direccion, "telefono" to telefono,
                    "correo" to correo, "usuario" to usuario, "contrasena" to crearHash(contrasena)
                )
            )
            // Si resultado es -1L, ocurrió un error de inserción
            resultado != -1L
        } catch (e: Exception) {
            e.printStackTrace() // Imprime el error exacto en Logcat
            false
        }
    }

    private fun existe(tabla: String, columna: String, valor: String): Boolean =
        readableDatabase.rawQuery(
            "SELECT 1 FROM $tabla WHERE $columna = ? COLLATE NOCASE LIMIT 1", arrayOf(valor)
        ).use { it.moveToFirst() }

    fun existeUsuario(usuario: String): Boolean = existe("usuarios", "usuario", usuario)
    fun existeCorreo(correo: String): Boolean = existe("usuarios", "correo", correo)
    fun existeTelefono(telefono: String): Boolean = existe("usuarios", "telefono", telefono)

    /** Devuelve el nombre del usuario si el usuario y la contraseña son correctos; si no, null. */
    fun validarLogin(usuario: String, contrasena: String): String? {
        readableDatabase.rawQuery(
            "SELECT nombre, contrasena FROM usuarios WHERE usuario = ?", arrayOf(usuario)
        ).use { c ->
            if (c.moveToFirst() && verificarHash(contrasena, c.getString(1) ?: "")) {
                return c.getString(0) ?: usuario
            }
        }
        return null
    }

    /** Cambia la contraseña del usuario que tenga ese correo. false si el correo no existe. */
    fun restablecerContrasena(correo: String, nueva: String): Boolean {
        val filas = writableDatabase.update(
            "usuarios", valores("contrasena" to crearHash(nueva)),
            "correo = ? COLLATE NOCASE", arrayOf(correo)
        )
        return filas > 0
    }

    fun obtenerPersonal(): ArrayList<Personal> {
        val list = ArrayList<Personal>()
        readableDatabase.rawQuery(
            "SELECT id_usuario, nombre, direccion, telefono, correo, usuario " +
                "FROM usuarios ORDER BY nombre COLLATE NOCASE ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Personal(
                        id_usuario = c.getInt(0),
                        nombre = c.getString(1) ?: "",
                        direccion = c.getString(2) ?: "",
                        telefono = c.getString(3) ?: "",
                        correo = c.getString(4) ?: "",
                        usuario = c.getString(5) ?: ""
                    )
                )
            }
        }
        return list
    }

    // ------------------------------------------------------------------
    // Clientes
    // ------------------------------------------------------------------

    fun obtenerClientes(): ArrayList<Cliente> {
        val list = ArrayList<Cliente>()
        readableDatabase.rawQuery(
            "SELECT id_cliente, nombre, direccion, telefono, correo " +
                "FROM clientes ORDER BY nombre COLLATE NOCASE ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Cliente(
                        id_cliente = c.getInt(0),
                        nombre = c.getString(1) ?: "",
                        direccion = c.getString(2) ?: "",
                        telefono = c.getString(3) ?: "",
                        correo = c.getString(4) ?: ""
                    )
                )
            }
        }
        return list
    }

    fun insertarCliente(nombre: String, direccion: String, telefono: String, correo: String): Boolean =
        writableDatabase.insert(
            "clientes", null,
            valores("nombre" to nombre, "direccion" to direccion, "telefono" to telefono, "correo" to correo)
        ) != -1L

    fun actualizarCliente(id: Int, nombre: String, direccion: String, telefono: String, correo: String): Boolean =
        writableDatabase.update(
            "clientes",
            valores("nombre" to nombre, "direccion" to direccion, "telefono" to telefono, "correo" to correo),
            "id_cliente = ?", arrayOf(id.toString())
        ) > 0

    fun eliminarCliente(id: Int): Boolean =
        writableDatabase.delete("clientes", "id_cliente = ?", arrayOf(id.toString())) > 0

    // ------------------------------------------------------------------
    // Categorías y proveedores
    // ------------------------------------------------------------------

    fun obtenerCategorias(): ArrayList<Categoria> {
        val list = ArrayList<Categoria>()
        readableDatabase.rawQuery(
            "SELECT id_categoria, nombre FROM categorias ORDER BY nombre COLLATE NOCASE ASC", null
        ).use { c ->
            while (c.moveToNext()) list.add(Categoria(c.getInt(0), c.getString(1) ?: ""))
        }
        return list
    }

    /** false si ya existe una categoría con ese nombre. */
    fun insertarCategoria(nombre: String): Boolean =
        writableDatabase.insert("categorias", null, valores("nombre" to nombre)) != -1L

    fun actualizarCategoria(id: Int, nombre: String): Boolean =
        writableDatabase.update(
            "categorias", valores("nombre" to nombre), "id_categoria = ?", arrayOf(id.toString())
        ) > 0

    /** Elimina la categoría; los productos que la tenían quedan "sin categoría". */
    fun eliminarCategoria(id: Int): Boolean =
        writableDatabase.delete("categorias", "id_categoria = ?", arrayOf(id.toString())) > 0

    /** Cuántos productos usan esta categoría. */
    fun contarProductosDeCategoria(id: Int): Int =
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM productos WHERE id_categoria = ?", arrayOf(id.toString())
        ).use { if (it.moveToFirst()) it.getInt(0) else 0 }

    fun obtenerProveedores(): ArrayList<Proveedor> {
        val list = ArrayList<Proveedor>()
        readableDatabase.rawQuery(
            "SELECT id_proveedor, nombre, telefono FROM proveedores ORDER BY nombre COLLATE NOCASE ASC", null
        ).use { c ->
            while (c.moveToNext()) list.add(Proveedor(c.getInt(0), c.getString(1) ?: "", c.getString(2) ?: ""))
        }
        return list
    }

    /** false si ya existe un proveedor con ese nombre. */
    fun insertarProveedor(nombre: String, telefono: String): Boolean =
        writableDatabase.insert(
            "proveedores", null, valores("nombre" to nombre, "telefono" to telefono)
        ) != -1L

    // ------------------------------------------------------------------
    // Productos (el stock actual es la suma de sus lotes)
    // ------------------------------------------------------------------

    private fun consultarProductos(where: String, args: Array<String>): ArrayList<Producto> {
        val list = ArrayList<Producto>()
        val sql = """
            SELECT p.id_producto, p.codigo_barras, p.nombre, p.precio, p.stock_minimo,
                   COALESCE((SELECT SUM(l.stock_actual) FROM lotes l WHERE l.id_producto = p.id_producto), 0),
                   COALESCE(p.id_categoria, 0), COALESCE(c.nombre, ''),
                   COALESCE(p.id_proveedor, 0), COALESCE(v.nombre, '')
            FROM productos p
            LEFT JOIN categorias c ON c.id_categoria = p.id_categoria
            LEFT JOIN proveedores v ON v.id_proveedor = p.id_proveedor
            $where
            ORDER BY p.nombre COLLATE NOCASE ASC
        """.trimIndent()
        readableDatabase.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Producto(
                        id_producto = c.getInt(0),
                        codigo_barras = c.getString(1) ?: "",
                        nombre = c.getString(2) ?: "",
                        precio = c.getDouble(3),
                        stock_minimo = c.getInt(4),
                        stock = c.getInt(5),
                        id_categoria = c.getInt(6),
                        categoria = c.getString(7) ?: "",
                        id_proveedor = c.getInt(8),
                        proveedor = c.getString(9) ?: ""
                    )
                )
            }
        }
        return list
    }

    /** [filtro] busca por nombre o código de barras; [categoria] vacío = todas. */
    fun obtenerProductos(filtro: String = "", categoria: String = ""): ArrayList<Producto> {
        val where = StringBuilder("WHERE 1 = 1")
        val args = ArrayList<String>()
        if (filtro.isNotBlank()) {
            where.append(" AND (p.nombre LIKE ? OR p.codigo_barras LIKE ?)")
            args.add("%$filtro%")
            args.add("%$filtro%")
        }
        if (categoria.isNotBlank()) {
            where.append(" AND c.nombre = ?")
            args.add(categoria)
        }
        return consultarProductos(where.toString(), args.toTypedArray())
    }

    fun obtenerProducto(id: Int): Producto? =
        consultarProductos("WHERE p.id_producto = ?", arrayOf(id.toString())).firstOrNull()

    fun existeCodigoBarras(codigo: String, excluirId: Int): Boolean =
        readableDatabase.rawQuery(
            "SELECT 1 FROM productos WHERE codigo_barras = ? AND id_producto <> ? LIMIT 1",
            arrayOf(codigo, excluirId.toString())
        ).use { it.moveToFirst() }

    fun insertarProducto(
        codigo: String, nombre: String, precio: Double, stockMinimo: Int, idCategoria: Int, idProveedor: Int
    ): Boolean =
        writableDatabase.insert(
            "productos", null,
            valores(
                "codigo_barras" to codigo, "nombre" to nombre, "precio" to precio,
                "stock_minimo" to stockMinimo,
                "id_categoria" to (if (idCategoria > 0) idCategoria else null),
                "id_proveedor" to (if (idProveedor > 0) idProveedor else null)
            )
        ) != -1L

    fun actualizarProducto(
        id: Int, codigo: String, nombre: String, precio: Double, stockMinimo: Int, idCategoria: Int, idProveedor: Int
    ): Boolean =
        writableDatabase.update(
            "productos",
            valores(
                "codigo_barras" to codigo, "nombre" to nombre, "precio" to precio,
                "stock_minimo" to stockMinimo,
                "id_categoria" to (if (idCategoria > 0) idCategoria else null),
                "id_proveedor" to (if (idProveedor > 0) idProveedor else null)
            ),
            "id_producto = ?", arrayOf(id.toString())
        ) > 0

    /** Elimina el producto y (en cascada) sus lotes. El historial de ventas se conserva. */
    fun eliminarProducto(id: Int): Boolean =
        writableDatabase.delete("productos", "id_producto = ?", arrayOf(id.toString())) > 0

    // ------------------------------------------------------------------
    // Lotes
    // ------------------------------------------------------------------

    /** Lotes con existencias, los que vencen primero aparecen arriba. */
    fun obtenerLotes(): ArrayList<Lote> {
        val list = ArrayList<Lote>()
        val sql = """
            SELECT l.codigo_lote, p.nombre, l.fecha_vencimiento, l.stock_actual, l.stock_total,
                   CAST(ROUND(julianday(l.fecha_vencimiento) - julianday(date('now', 'localtime'))) AS INTEGER)
            FROM lotes l
            JOIN productos p ON p.id_producto = l.id_producto
            WHERE l.stock_actual > 0
            ORDER BY l.fecha_vencimiento ASC, l.id_lote ASC
        """.trimIndent()
        readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Lote(
                        id_lote = c.getString(0) ?: "",
                        nombre_producto = c.getString(1) ?: "",
                        fecha_vencimiento = c.getString(2) ?: "",
                        stock_actual = c.getInt(3),
                        stock_total = c.getInt(4),
                        dias_restantes = c.getInt(5)
                    )
                )
            }
        }
        return list
    }

    fun insertarLote(codigo: String, idProducto: Int, fechaIso: String, cantidad: Int): Boolean =
        writableDatabase.insert(
            "lotes", null,
            valores(
                "codigo_lote" to codigo, "id_producto" to idProducto,
                "fecha_vencimiento" to fechaIso, "stock_actual" to cantidad, "stock_total" to cantidad
            )
        ) != -1L

    // ------------------------------------------------------------------
    // Ventas
    // ------------------------------------------------------------------

    private fun condicionPeriodo(periodo: Int): String = when (periodo) {
        PERIODO_HOY -> "date(fecha) = date('now', 'localtime')"
        PERIODO_SEMANA -> "date(fecha) >= date('now', 'localtime', '-6 days')"
        else -> "strftime('%Y-%m', fecha) = strftime('%Y-%m', 'now', 'localtime')"
    }

    private fun leerVentas(sql: String): ArrayList<Venta> {
        val list = ArrayList<Venta>()
        readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                list.add(Venta(c.getInt(0), c.getString(1) ?: "", c.getDouble(2), c.getString(3) ?: ""))
            }
        }
        return list
    }

    /** Ventas del periodo, las más recientes primero. [limite] = -1 significa sin límite. */
    fun obtenerVentas(periodo: Int, limite: Int = -1): ArrayList<Venta> =
        leerVentas(
            "SELECT id_venta, fecha, total, metodo_pago FROM ventas " +
                "WHERE ${condicionPeriodo(periodo)} ORDER BY id_venta DESC LIMIT $limite"
        )

    fun obtenerUltimasVentas(limite: Int): ArrayList<Venta> =
        leerVentas("SELECT id_venta, fecha, total, metodo_pago FROM ventas ORDER BY id_venta DESC LIMIT $limite")

    fun resumenVentas(periodo: Int): ResumenVentas {
        val cond = condicionPeriodo(periodo)
        var total = 0.0
        var cantidad = 0
        readableDatabase.rawQuery(
            "SELECT COALESCE(SUM(total), 0), COUNT(*) FROM ventas WHERE $cond", null
        ).use { c ->
            if (c.moveToFirst()) {
                total = c.getDouble(0)
                cantidad = c.getInt(1)
            }
        }
        val porMetodo = LinkedHashMap<String, Double>()
        readableDatabase.rawQuery(
            "SELECT metodo_pago, SUM(total) FROM ventas WHERE $cond GROUP BY metodo_pago", null
        ).use { c ->
            while (c.moveToNext()) porMetodo[c.getString(0) ?: ""] = c.getDouble(1)
        }
        return ResumenVentas(total, cantidad, porMetodo)
    }

    /** Líneas de detalle de una venta: "2 x Leche entera 1 L ($27.00)". */
    fun obtenerDetalleVenta(idVenta: Int): List<String> {
        val lineas = ArrayList<String>()
        readableDatabase.rawQuery(
            "SELECT nombre_producto, SUM(cantidad), precio_unitario FROM detalle_venta " +
                "WHERE id_venta = ? GROUP BY nombre_producto, precio_unitario",
            arrayOf(idVenta.toString())
        ).use { c ->
            while (c.moveToNext()) {
                lineas.add("${c.getInt(1)} x ${c.getString(0) ?: ""} (${Formato.moneda(c.getDouble(2))})")
            }
        }
        return lineas
    }

    fun actualizarMetodoPago(idVenta: Int, metodoPago: String): Boolean =
        writableDatabase.update(
            "ventas", valores("metodo_pago" to metodoPago), "id_venta = ?", arrayOf(idVenta.toString())
        ) > 0

    /** Anula la venta y devuelve las piezas a los lotes de donde salieron. */
    fun eliminarVenta(idVenta: Int): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val devoluciones = ArrayList<Pair<Long, Int>>()
            db.rawQuery(
                "SELECT id_lote, cantidad FROM detalle_venta WHERE id_venta = ? AND id_lote IS NOT NULL",
                arrayOf(idVenta.toString())
            ).use { c ->
                while (c.moveToNext()) devoluciones.add(Pair(c.getLong(0), c.getInt(1)))
            }
            for ((idLote, cantidad) in devoluciones) {
                // Si el lote ya fue eliminado, simplemente no se actualiza nada
                db.execSQL(
                    "UPDATE lotes SET stock_actual = stock_actual + ? WHERE id_lote = ?",
                    arrayOf<Any>(cantidad, idLote)
                )
            }
            val filas = db.delete("ventas", "id_venta = ?", arrayOf(idVenta.toString()))
            db.setTransactionSuccessful()
            return filas > 0
        } finally {
            db.endTransaction()
        }
    }

    /**
     * Registra la venta de [cantidad] piezas de un producto. Descuenta las existencias de los
     * lotes con la caducidad más cercana primero (PEPS) y nunca vende lotes ya vencidos.
     * Devuelve null si todo salió bien, o el texto del error.
     */
    fun registrarVenta(idProducto: Int, cantidad: Int, metodoPago: String, usuario: String): String? {
        val db = writableDatabase
        db.beginTransaction()
        try {
            var nombre = ""
            var precio = 0.0
            var existe = false
            db.rawQuery(
                "SELECT nombre, precio FROM productos WHERE id_producto = ?", arrayOf(idProducto.toString())
            ).use { c ->
                if (c.moveToFirst()) {
                    existe = true
                    nombre = c.getString(0) ?: ""
                    precio = c.getDouble(1)
                }
            }
            if (!existe) return "El producto ya no existe"

            // Lotes vendibles (con existencias y sin vencer), el que vence primero va primero
            val lotes = ArrayList<Pair<Long, Int>>()
            db.rawQuery(
                "SELECT id_lote, stock_actual FROM lotes " +
                    "WHERE id_producto = ? AND stock_actual > 0 " +
                    "AND fecha_vencimiento >= date('now', 'localtime') " +
                    "ORDER BY fecha_vencimiento ASC, id_lote ASC",
                arrayOf(idProducto.toString())
            ).use { c ->
                while (c.moveToNext()) lotes.add(Pair(c.getLong(0), c.getInt(1)))
            }
            val disponible = lotes.sumOf { it.second }
            if (cantidad > disponible) return "Existencias insuficientes (disponibles sin vencer: $disponible)"

            val idVenta = db.insert(
                "ventas", null,
                valores(
                    "fecha" to Formato.ahora(), "total" to precio * cantidad,
                    "metodo_pago" to metodoPago, "usuario" to usuario
                )
            )
            if (idVenta == -1L) return "No se pudo guardar la venta"

            var pendiente = cantidad
            for ((idLote, stockLote) in lotes) {
                if (pendiente <= 0) break
                val tomar = minOf(pendiente, stockLote)
                db.execSQL(
                    "UPDATE lotes SET stock_actual = stock_actual - ? WHERE id_lote = ?",
                    arrayOf<Any>(tomar, idLote)
                )
                db.insert(
                    "detalle_venta", null,
                    valores(
                        "id_venta" to idVenta, "id_producto" to idProducto, "id_lote" to idLote,
                        "nombre_producto" to nombre, "cantidad" to tomar, "precio_unitario" to precio
                    )
                )
                pendiente -= tomar
            }
            db.setTransactionSuccessful()
            return null
        } finally {
            db.endTransaction()
        }
    }
}
