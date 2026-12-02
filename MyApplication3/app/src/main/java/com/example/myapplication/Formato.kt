package com.example.myapplication

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Funciones para dar formato a dinero y fechas. */
object Formato {
    val localeMx: Locale = Locale.forLanguageTag("es-MX")

    fun moneda(valor: Double): String = String.format(localeMx, "$%,.2f", valor)

    /** "Jueves 22 de octubre de 2026" */
    fun fechaLarga(fecha: Date = Date()): String {
        val texto = SimpleDateFormat("EEEE d 'de' MMMM 'de' yyyy", localeMx).format(fecha)
        return texto.replaceFirstChar { it.uppercase(localeMx) }
    }

    /** Fecha de hoy + [dias] en formato yyyy-MM-dd. */
    fun isoDesdeHoy(dias: Int): String {
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_YEAR, dias)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.time)
    }

    /** Fecha y hora actual en formato yyyy-MM-dd HH:mm:ss (hora local). */
    fun ahora(): String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())

    /** "2026-10-29" -> "29 oct 2026" */
    fun fechaCorta(iso: String): String {
        return try {
            val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso.take(10))
            if (fecha == null) iso else SimpleDateFormat("d MMM yyyy", localeMx).format(fecha).replace(".", "")
        } catch (e: Exception) {
            iso
        }
    }

    /** "2026-10-22 11:42:05" -> "22 oct · 11:42" */
    fun fechaHora(iso: String): String {
        return try {
            val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).parse(iso)
            if (fecha == null) iso else SimpleDateFormat("d MMM · HH:mm", localeMx).format(fecha).replace(".", "")
        } catch (e: Exception) {
            iso
        }
    }

    fun plural(cantidad: Int, singular: String, plural: String): String =
        if (cantidad == 1) "1 $singular" else "$cantidad $plural"
}
