package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** Lotes y caducidad: los que vencen primero aparecen arriba. */
class LotesFragment : Fragment(R.layout.fragment_lotes) {

    private enum class Filtro { TODOS, POR_VENCER, VENCIDOS }

    private lateinit var db: DatabaseHelper
    private lateinit var rv: RecyclerView
    private lateinit var tvVacio: TextView
    private lateinit var chipTodos: TextView
    private lateinit var chipPorVencer: TextView
    private lateinit var chipVencidos: TextView
    private var filtro = Filtro.TODOS

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper.getInstance(requireContext())

        rv = view.findViewById(R.id.rvLotes)
        tvVacio = view.findViewById(R.id.tvVacioLotes)
        chipTodos = view.findViewById(R.id.chipTodos)
        chipPorVencer = view.findViewById(R.id.chipPorVencer)
        chipVencidos = view.findViewById(R.id.chipVencidos)
        rv.layoutManager = LinearLayoutManager(requireContext())

        chipTodos.setOnClickListener { cambiarFiltro(Filtro.TODOS) }
        chipPorVencer.setOnClickListener { cambiarFiltro(Filtro.POR_VENCER) }
        chipVencidos.setOnClickListener { cambiarFiltro(Filtro.VENCIDOS) }

        view.findViewById<View>(R.id.btnRegistrarLote).setOnClickListener {
            Dialogos.registrarLote(requireContext(), db) { cargar() }
        }

        cargar()
    }

    private fun cambiarFiltro(nuevo: Filtro) {
        filtro = nuevo
        cargar()
    }

    private fun cargar() {
        Ui.estiloChip(chipTodos, filtro == Filtro.TODOS)
        Ui.estiloChip(chipPorVencer, filtro == Filtro.POR_VENCER)
        Ui.estiloChip(chipVencidos, filtro == Filtro.VENCIDOS)

        val todos = db.obtenerLotes()
        val lista = ArrayList<Lote>()
        for (lote in todos) {
            val incluir = when (filtro) {
                Filtro.TODOS -> true
                Filtro.POR_VENCER -> lote.dias_restantes in 0..DatabaseHelper.DIAS_POR_VENCER
                Filtro.VENCIDOS -> lote.dias_restantes < 0
            }
            if (incluir) lista.add(lote)
        }
        rv.adapter = LoteAdapter(lista)
        tvVacio.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
    }
}
