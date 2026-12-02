package com.example.myapplication

import android.content.Context
import android.widget.TextView
import android.widget.Toast

/** Pequeñas utilidades de interfaz compartidas por varias pantallas. */
object Ui {
    fun dp(ctx: Context, valor: Int): Int = (valor * ctx.resources.displayMetrics.density).toInt()

    fun toast(ctx: Context, mensaje: String) {
        Toast.makeText(ctx, mensaje, Toast.LENGTH_SHORT).show()
    }

    /** Estilo de los "chips" de filtro: oscuro si está seleccionado, gris si no. */
    fun estiloChip(chip: TextView, seleccionado: Boolean) {
        chip.setBackgroundColor(if (seleccionado) 0xFF424242.toInt() else 0xFFE0E0E0.toInt())
        chip.setTextColor(if (seleccionado) 0xFFFFFFFF.toInt() else 0xFF757575.toInt())
    }
}
