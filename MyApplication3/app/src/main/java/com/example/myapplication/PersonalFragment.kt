package com.example.myapplication

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** Personal: usuarios registrados en la app (usa PersonalAdapter / item_personal). */
class PersonalFragment : Fragment(R.layout.fragment_personal) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val db = DatabaseHelper.getInstance(requireContext())
        val rv = view.findViewById<RecyclerView>(R.id.rvPersonal)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = PersonalAdapter(db.obtenerPersonal())
    }
}
