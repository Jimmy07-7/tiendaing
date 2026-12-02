package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class MenuPrincipal : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Sin sesión no se puede entrar al menú
        if (!SessionManager.haySesion(this)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_menu_principal)

        val raiz = findViewById<View>(R.id.main)
        val contenedor = findViewById<View>(R.id.fragment_container)
        bottomNav = findViewById(R.id.bottom_navigation)

        // Deja libres las barras del sistema (hora/batería arriba, navegación abajo)
        ViewCompat.setOnApplyWindowInsetsListener(raiz) { _, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            contenedor.setPadding(barras.left, barras.top, barras.right, 0)
            bottomNav.setPadding(barras.left, 0, barras.right, barras.bottom)
            WindowInsetsCompat.CONSUMED
        }

        // Cargar Inicio por defecto al abrir la pantalla
        if (savedInstanceState == null) {
            reemplazarFragment(inicioFragment())
        }

        // Escuchar cuando el usuario presiona un botón del menú
        bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment? = when (item.itemId) {
                R.id.nav_inicio -> inicioFragment()
                R.id.nav_productos -> ProductosFragment()
                R.id.nav_lotes -> LotesFragment()
                R.id.nav_ventas -> VentasFragment()
                R.id.nav_mas -> MasFragment()
                else -> null
            }
            if (fragment != null) reemplazarFragment(fragment)
            fragment != null
        }
        bottomNav.setOnItemReselectedListener { }
    }

    /** Cambia de pestaña y limpia las pantallas secundarias que estuvieran abiertas. */
    private fun reemplazarFragment(fragment: Fragment) {
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    /** Lo usan los fragments para saltar a otra pestaña (ej. "Ver todas" -> Ventas). */
    fun irA(itemId: Int) {
        bottomNav.selectedItemId = itemId
    }

    /** Abre una pantalla secundaria (formulario, clientes...) con botón "Atrás". */
    fun abrirSubpantalla(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}
