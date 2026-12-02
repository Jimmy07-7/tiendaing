package com.example.myapplication

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class recuperar : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recuperar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val db = DatabaseHelper.getInstance(this)

        // Referencias a los componentes del diseño
        val etCorreo = findViewById<EditText>(R.id.etCorreoRecuperar)
        val etNueva = findViewById<EditText>(R.id.etNuevaPassword)
        val etConfirmar = findViewById<EditText>(R.id.etConfirmarNueva)
        val btnEnviar = findViewById<Button>(R.id.btnEnviar)
        val tvVolver = findViewById<TextView>(R.id.tvVolverLoginRecuperar)

        // La app no tiene servidor de correo: se restablece la contraseña directamente
        btnEnviar.setOnClickListener {
            val correo = etCorreo.text.toString().trim()
            val nueva = etNueva.text.toString()
            val confirmar = etConfirmar.text.toString()

            if (correo.isEmpty() || nueva.isEmpty() || confirmar.isEmpty()) {
                Ui.toast(this, "Completa todos los campos")
            } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                Ui.toast(this, "El correo no es válido")
            } else if (nueva.length < 6) {
                Ui.toast(this, "La contraseña debe tener al menos 6 caracteres")
            } else if (nueva != confirmar) {
                Ui.toast(this, "Las contraseñas no coinciden")
            } else if (!db.restablecerContrasena(correo, nueva)) {
                Ui.toast(this, "No hay ninguna cuenta con ese correo")
            } else {
                Ui.toast(this, "Contraseña actualizada. Ya puedes iniciar sesión")
                finish()
            }
        }

        // Acción para regresar al Login
        tvVolver.setOnClickListener {
            finish() // Cierra la pantalla actual y regresa a la anterior
        }
    }
}
