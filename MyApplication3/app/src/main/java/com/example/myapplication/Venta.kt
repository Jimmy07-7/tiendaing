package com.example.myapplication

class Venta(
    val id_venta: Int,
    val fecha: String,       // yyyy-MM-dd HH:mm:ss
    val total: Double,
    val metodo_pago: String
)

/** Totales de ventas de un periodo (hoy, semana o mes). */
class ResumenVentas(
    val total: Double,
    val cantidad: Int,
    val porMetodo: Map<String, Double>
)
