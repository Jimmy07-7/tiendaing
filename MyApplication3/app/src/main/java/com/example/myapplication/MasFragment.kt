package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment

/** Más opciones: categorías, proveedores, resurtir, reportes, clientes, personal y cerrar sesión. */
class MasFragment : Fragment(R.layout.fragment_mas) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()
        val db = DatabaseHelper.getInstance(ctx)
        val menu = requireActivity() as MenuPrincipal

        view.findViewById<TextView>(R.id.tvCerDesc).text =
            "Salir de la cuenta ${SessionManager.usuario(ctx) ?: ""}".trim()

        view.findViewById<View>(R.id.btnCategorias).setOnClickListener { Dialogos.listaCategorias(ctx, db) }
        view.findViewById<View>(R.id.btnProveedores).setOnClickListener { Dialogos.listaProveedores(ctx, db) }
        view.findViewById<View>(R.id.btnResurtir).setOnClickListener { Dialogos.resurtir(ctx, db) }
        view.findViewById<View>(R.id.btnReportes).setOnClickListener { menu.irA(R.id.nav_ventas) }
        view.findViewById<View>(R.id.btnClientes).setOnClickListener { menu.abrirSubpantalla(ClientesFragment()) }
        view.findViewById<View>(R.id.btnPersonal).setOnClickListener { menu.abrirSubpantalla(PersonalFragment()) }

        view.findViewById<View>(R.id.btnCerrarSesion).setOnClickListener {
            Dialogos.confirmar(ctx, "Cerrar sesión", "¿Quieres salir de tu cuenta?", "Salir") {
                SessionManager.cerrar(ctx)
                val intent = Intent(ctx, LoginActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
            }
        }
    }
}
