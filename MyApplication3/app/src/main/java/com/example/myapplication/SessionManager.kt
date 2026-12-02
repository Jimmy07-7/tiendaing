package com.example.myapplication

import android.content.Context

/** Guarda quién tiene la sesión iniciada (para saltar el login y para "Cerrar sesión"). */
object SessionManager {
    private const val PREFS = "sesion_tienda"
    private const val KEY_USUARIO = "usuario"
    private const val KEY_NOMBRE = "nombre"

    fun iniciar(context: Context, usuario: String, nombre: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_USUARIO, usuario)
            .putString(KEY_NOMBRE, nombre)
            .apply()
    }

    fun usuario(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_USUARIO, null)

    fun nombre(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_NOMBRE, null)

    fun haySesion(context: Context): Boolean = usuario(context) != null

    fun cerrar(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
