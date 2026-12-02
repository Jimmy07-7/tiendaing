package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * Ventas y reportes. CRUD de ventas:
 *  - Crear: botón "Nueva venta".
 *  - Leer: lista por periodo + "Ver detalle".
 *  - Actualizar: tocar una venta -> "Cambiar método de pago".
 *  - Eliminar: tocar una venta -> "Eliminar venta" (devuelve el stock a sus lotes).
 */
class VentasFragment : Fragment(R.layout.fragment_ventas) {

    private lateinit var db: DatabaseHelper
    private lateinit var rv: RecyclerView
    private lateinit var tvSinVentas: TextView
    private lateinit var tvTituloLista: TextView
    private lateinit var chipHoy: TextView
    private lateinit var chipSemana: TextView
    private lateinit var chipMes: TextView
    private var periodo = DatabaseHelper.PERIODO_HOY

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper.getInstance(requireContext())

        rv = view.findViewById(R.id.rvVentas)
        tvSinVentas = view.findViewById(R.id.tvSinVentas)
        tvTituloLista = view.findViewById(R.id.tvTituloLista)
        chipHoy = view.findViewById(R.id.chipHoy)
        chipSemana = view.findViewById(R.id.chipSemana)
        chipMes = view.findViewById(R.id.chipMes)
        rv.layoutManager = LinearLayoutManager(requireContext())

        chipHoy.setOnClickListener { cambiarPeriodo(DatabaseHelper.PERIODO_HOY) }
        chipSemana.setOnClickListener { cambiarPeriodo(DatabaseHelper.PERIODO_SEMANA) }
        chipMes.setOnClickListener { cambiarPeriodo(DatabaseHelper.PERIODO_MES) }

        view.findViewById<View>(R.id.btnNuevaVenta).setOnClickListener {
            Dialogos.nuevaVenta(requireContext(), db) { cargar() }
        }
        view.findViewById<View>(R.id.tvExportar).setOnClickListener { exportar() }

        cargar()
    }

    private fun cambiarPeriodo(nuevo: Int) {
        periodo = nuevo
        cargar()
    }

    private fun cargar() {
        val raiz = requireView()
        Ui.estiloChip(chipHoy, periodo == DatabaseHelper.PERIODO_HOY)
        Ui.estiloChip(chipSemana, periodo == DatabaseHelper.PERIODO_SEMANA)
        Ui.estiloChip(chipMes, periodo == DatabaseHelper.PERIODO_MES)
        tvTituloLista.text = when (periodo) {
            DatabaseHelper.PERIODO_HOY -> "Ventas del día"
            DatabaseHelper.PERIODO_SEMANA -> "Ventas de la semana"
            else -> "Ventas del mes"
        }

        // Tarjetas de resumen
        val resumen = db.resumenVentas(periodo)
        raiz.findViewById<TextView>(R.id.tvTotalVendido).text = Formato.moneda(resumen.total)
        raiz.findViewById<TextView>(R.id.tvNumVentasPeriodo).text = resumen.cantidad.toString()

        // Por método de pago (las barras son proporcionales al total)
        mostrarMetodo(raiz, "Efectivo", R.id.tvMontoEfectivo, R.id.barEfectivo, resumen)
        mostrarMetodo(raiz, "Tarjeta", R.id.tvMontoTarjeta, R.id.barTarjeta, resumen)
        mostrarMetodo(raiz, "Transferencia", R.id.tvMontoTransferencia, R.id.barTransferencia, resumen)

        // Lista de ventas (máximo 100 para que la pantalla sea fluida)
        val ventas = db.obtenerVentas(periodo, 100)
        rv.adapter = VentaAdapter(ventas) { venta ->
            Dialogos.opcionesVenta(requireContext(), db, venta) { cargar() }
        }
        tvSinVentas.visibility = if (ventas.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun mostrarMetodo(raiz: View, metodo: String, idMonto: Int, idBarra: Int, resumen: ResumenVentas) {
        val monto = resumen.porMetodo[metodo] ?: 0.0
        raiz.findViewById<TextView>(idMonto).text = Formato.moneda(monto)
        val barra = raiz.findViewById<View>(idBarra)
        val params = barra.layoutParams as LinearLayout.LayoutParams
        params.weight = if (resumen.total > 0) (monto / resumen.total * 100).toFloat() else 0f
        barra.layoutParams = params
    }

    /** Comparte las ventas del periodo como texto CSV (WhatsApp, correo, Drive...). */
    private fun exportar() {
        val ventas = db.obtenerVentas(periodo)
        if (ventas.isEmpty()) {
            Ui.toast(requireContext(), "No hay ventas para exportar")
            return
        }
        val csv = StringBuilder("id_venta,fecha,metodo_pago,total\n")
        for (v in ventas) {
            csv.append(v.id_venta).append(',').append(v.fecha).append(',')
                .append(v.metodo_pago).append(',').append(String.format(java.util.Locale.US, "%.2f", v.total))
                .append('\n')
        }
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_SUBJECT, "Reporte de ventas")
        intent.putExtra(Intent.EXTRA_TEXT, csv.toString())
        startActivity(Intent.createChooser(intent, "Exportar ventas"))
    }
}
