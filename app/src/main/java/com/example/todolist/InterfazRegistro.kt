package com.example.todolist

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.todolist.api.dto.CreateUser
import com.example.todolist.api.dto.RetrofitClient
import database.AppDatabase
import database.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class InterfazRegistro : AppCompatActivity() {

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_interfaz_registro)

        db = AppDatabase.getDatabase(this)

        val etNombre = findViewById<EditText>(R.id.reNombre)
        val etCorreo = findViewById<EditText>(R.id.reCorreo)
        val etContrasena = findViewById<EditText>(R.id.reContrasena)
        val btnRegistrar = findViewById<Button>(R.id.btnCreateAccount)
        val btnCancelar = findViewById<Button>(R.id.btnCancel)

        btnRegistrar.setOnClickListener {
            val nombreInput = etNombre.text.toString().trim()
            val correoInput = etCorreo.text.toString().trim()
            val contrasenaInput = etContrasena.text.toString().trim()

            if (nombreInput.isEmpty() || correoInput.isEmpty() || contrasenaInput.isEmpty()) {
                Toast.makeText(this, getString(R.string.name_cannot_be_empty), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch(Dispatchers.IO) {
                var usuarioCreadoApi: com.example.todolist.api.dto.User? = null

                try {
                    val createUserDto = CreateUser(
                        name = nombreInput,
                        email = correoInput,
                        password = contrasenaInput,
                        photoUrl = "https://example.com/photo.png"
                    )

                    val response = RetrofitClient.api.createUser(createUserDto)
                    if (response.isSuccessful) {
                        usuarioCreadoApi = response.body()
                    }
                } catch (e: Exception) {
                    Log.e("API_ERROR", "API no disponible o sin conexión", e)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@InterfazRegistro, "Modo offline: Registrado en base local", Toast.LENGTH_SHORT).show()
                    }
                }

                // Registrar el usuario localmente en Room
                val nuevoUsuarioLocal = Usuario(
                    id = 0,
                    usuario = nombreInput,
                    correo = correoInput,
                    contrasena = contrasenaInput
                )
                val idGenerado = db.usuarioDao().registrarUsuario(nuevoUsuarioLocal).toInt()

                val prefs = getSharedPreferences("MiSesionApp", Context.MODE_PRIVATE)
                prefs.edit()
                    .putInt("ID_USUARIO_LOGUEADO", idGenerado)
                    .putString("API_USER_ID", usuarioCreadoApi?.id ?: idGenerado.toString())
                    .apply()

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@InterfazRegistro,
                        "¡Cuenta creada exitosamente (${usuarioCreadoApi?.name ?: nombreInput})!",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(this@InterfazRegistro, InterfazLista::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
            }
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }
}