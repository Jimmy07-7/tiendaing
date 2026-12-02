package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** Pantalla de Inicio: resumen del día tomado de la base de datos. */
class inicioFragment : Fragment(R.layout.fragment_inicio) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val db = DatabaseHelper.getInstance(requireContext())
        val menu = requireActivity() as MenuPrincipal

        view.findViewById<TextView>(R.id.tvFecha).text = Formato.fechaLarga()

        val hoy = db.resumenVentas(DatabaseHelper.PERIODO_HOY)
        view.findViewById<TextView>(R.id.tvVentasHoy).text = Formato.moneda(hoy.total)
        view.findViewById<TextView>(R.id.tvNumVentas).text = hoy.cantidad.toString()

        val bajos = db.obtenerProductos().count { it.stock < it.stock_minimo }
        view.findViewById<TextView>(R.id.tvStockBajo).text = Formato.plural(bajos, "producto", "productos")

        val porCaducar = db.obtenerLotes().count { it.dias_restantes <= DatabaseHelper.DIAS_POR_VENCER }
        view.findViewById<TextView>(R.id.tvPorCaducar).text = Formato.plural(porCaducar, "lote", "lotes")

        val ultimas = db.obtenerUltimasVentas(3)
        val rv = view.findViewById<RecyclerView>(R.id.rvUltimasVentas)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = VentaAdapter(ultimas)
        view.findViewById<View>(R.id.tvSinVentas).visibility = if (ultimas.isEmpty()) View.VISIBLE else View.GONE

        view.findViewById<View>(R.id.tvVerTodas).setOnClickListener { menu.irA(R.id.nav_ventas) }
        view.findViewById<View>(R.id.btnVerAlertas).setOnClickListener { menu.irA(R.id.nav_lotes) }
    }
}
