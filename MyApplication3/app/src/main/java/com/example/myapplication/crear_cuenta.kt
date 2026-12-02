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

class crear_cuenta : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_crear_cuenta)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val dbHelper = DatabaseHelper.getInstance(this)

        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etApellidos = findViewById<EditText>(R.id.etApellidos)
        val etRegUsuario = findViewById<EditText>(R.id.etRegUsuario)
        val etCorreo = findViewById<EditText>(R.id.etCorreo)
        val etDireccion = findViewById<EditText>(R.id.etDireccion)
        val etTelefono = findViewById<EditText>(R.id.etTelefono)
        val etRegPassword = findViewById<EditText>(R.id.etRegPassword)
        val etConfirmar = findViewById<EditText>(R.id.etConfirmar)

        val btnCrear = findViewById<Button>(R.id.btnCrear)
        val tvVolverLogin = findViewById<TextView>(R.id.tvVolverLogin)

        // "Volver a iniciar sesión" antes no hacía nada
        tvVolverLogin.setOnClickListener { finish() }

        btnCrear.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val apellidos = etApellidos.text.toString().trim()
            val nombreCompleto = "$nombre $apellidos".trim()

            val usuario = etRegUsuario.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val direccion = etDireccion.text.toString().trim()
            val telefono = etTelefono.text.toString().trim()
            val contrasena = etRegPassword.text.toString()
            val confirmar = etConfirmar.text.toString()

            // Validar que NINGÚN campo esté vacío
            if (nombre.isEmpty() || apellidos.isEmpty() || usuario.isEmpty() ||
                correo.isEmpty() || direccion.isEmpty() || telefono.isEmpty() || contrasena.isEmpty()
            ) {
                Ui.toast(this, "Por favor completa todos los campos")
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                Ui.toast(this, "El correo no es válido")
                return@setOnClickListener
            }
            if (telefono.length != 10 || !telefono.all { it.isDigit() }) {
                Ui.toast(this, "El teléfono debe tener 10 dígitos")
                return@setOnClickListener
            }
            if (contrasena.length < 6) {
                Ui.toast(this, "La contraseña debe tener al menos 6 caracteres")
                return@setOnClickListener
            }
            if (contrasena != confirmar) {
                Ui.toast(this, "Las contraseñas no coinciden")
                return@setOnClickListener
            }

            // Avisar exactamente qué dato ya está registrado
            if (dbHelper.existeUsuario(usuario)) {
                Ui.toast(this, "Ese usuario ya está registrado")
                return@setOnClickListener
            }
            if (dbHelper.existeCorreo(correo)) {
                Ui.toast(this, "Ese correo ya está registrado")
                return@setOnClickListener
            }
            if (dbHelper.existeTelefono(telefono)) {
                Ui.toast(this, "Ese teléfono ya está registrado")
                return@setOnClickListener
            }

            val exito = dbHelper.insertUser(nombreCompleto, direccion, telefono, correo, usuario, contrasena)
            if (exito) {
                Ui.toast(this, "¡Usuario registrado con éxito!")
                finish() // Regresa al Login tras registrar
            } else {
                Ui.toast(this, "No se pudo guardar el usuario")
            }
        }
    }
}
