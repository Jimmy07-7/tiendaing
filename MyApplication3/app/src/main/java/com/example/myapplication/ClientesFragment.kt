package com.example.myapplication

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** Directorio de clientes: listar, agregar, editar y eliminar. */
class ClientesFragment : Fragment(R.layout.fragment_clientes) {

    private lateinit var db: DatabaseHelper
    private lateinit var rv: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper.getInstance(requireContext())

        rv = view.findViewById(R.id.rvClientes)
        rv.layoutManager = LinearLayoutManager(requireContext())

        view.findViewById<View>(R.id.fabAgregarCliente).setOnClickListener {
            Dialogos.formularioCliente(requireContext(), db, null) { cargar() }
        }
        cargar()
    }

    private fun cargar() {
        rv.adapter = ClienteAdapter(
            db.obtenerClientes(),
            onEditar = { cliente ->
                Dialogos.formularioCliente(requireContext(), db, cliente) { cargar() }
            },
            onEliminar = { cliente ->
                Dialogos.confirmar(
                    requireContext(), "Eliminar cliente", "¿Eliminar a \"${cliente.nombre}\"?", "Eliminar"
                ) {
                    db.eliminarCliente(cliente.id_cliente)
                    cargar()
                }
            }
        )
    }
}
