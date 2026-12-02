package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Si ya hay una sesión iniciada, entra directo al menú
        if (SessionManager.haySesion(this)) {
            irAlMenu()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        val header = findViewById<View>(R.id.headerLogin)
        val paddingTopOriginal = header.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val teclado = insets.getInsets(WindowInsetsCompat.Type.ime())
            header.setPadding(header.paddingLeft, paddingTopOriginal + barras.top, header.paddingRight, header.paddingBottom)
            v.setPadding(barras.left, 0, barras.right, maxOf(barras.bottom, teclado.bottom))
            insets
        }

        val db = DatabaseHelper.getInstance(this)
        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)
        val tvOlvidaste = findViewById<TextView>(R.id.tvOlvidaste)
        val tvCrearCuenta = findViewById<TextView>(R.id.tvCrearCuenta)

        // Botón Entrar -> valida usuario y contraseña contra la base de datos
        btnEntrar.setOnClickListener {
            val usuario = etUsuario.text.toString().trim()
            val password = etPassword.text.toString()

            if (usuario.isEmpty() || password.isEmpty()) {
                Ui.toast(this, "Escribe tu usuario y contraseña")
                return@setOnClickListener
            }

            val nombre = db.validarLogin(usuario, password)
            if (nombre == null) {
                Ui.toast(this, "Usuario o contraseña incorrectos")
            } else {
                SessionManager.iniciar(this, usuario, nombre)
                irAlMenu()
            }
        }

        // Texto ¿Olvidaste tu contraseña? -> Navega a Recuperar Contraseña
        tvOlvidaste.setOnClickListener {
            startActivity(Intent(this, recuperar::class.java))
        }

        // Texto Crear Cuenta -> Navega a Crear Cuenta
        tvCrearCuenta.setOnClickListener {
            startActivity(Intent(this, crear_cuenta::class.java))
        }
    }

    private fun irAlMenu() {
        startActivity(Intent(this, MenuPrincipal::class.java))
        finish() // Cierra el Login para no regresar a él al presionar 'Atrás'
    }
}
