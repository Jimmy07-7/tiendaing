package com.example.myapplication

class Producto(
    val id_producto: Int,
    val codigo_barras: String,
    val nombre: String,
    val precio: Double,
    val stock: Int,          // se calcula sumando los lotes
    val stock_minimo: Int,
    val id_categoria: Int,   // 0 = sin categoría
    val categoria: String,
    val id_proveedor: Int,   // 0 = sin proveedor
    val proveedor: String
)

class Categoria(val id: Int, val nombre: String)

class Proveedor(val id: Int, val nombre: String, val telefono: String)
