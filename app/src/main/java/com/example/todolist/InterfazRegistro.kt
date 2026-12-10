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
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    // 1. Crear el objeto DTO (CreateUser) con URL válida por si el servidor la valida
                    val createUserDto = CreateUser(
                        name = nombreInput,
                        email = correoInput,
                        password = contrasenaInput,
                        photoUrl = "https://example.com/photo.png"
                    )

                    // 2. Hacer la petición POST a la API mediante Retrofit
                    val response = RetrofitClient.api.createUser(createUserDto)

                    if (response.isSuccessful) {
                        val usuarioCreadoApi = response.body()

                        // 3. Registrar también el usuario en la base de datos local (Room)
                        val nuevoUsuarioLocal = Usuario(
                            id = 0,
                            usuario = nombreInput,
                            correo = correoInput,
                            contrasena = contrasenaInput
                        )
                        val idGenerado = db.usuarioDao().registrarUsuario(nuevoUsuarioLocal).toInt()

                        // 4. Guardar la sesión localmente y el ID asignado por la API
                        val prefs = getSharedPreferences("MiSesionApp", Context.MODE_PRIVATE)
                        prefs.edit()
                            .putInt("ID_USUARIO_LOGUEADO", idGenerado)
                            .putString("API_USER_ID", usuarioCreadoApi?.id)
                            .apply()

                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@InterfazRegistro,
                                "¡Cuenta creada exitosamente (${usuarioCreadoApi?.name ?: nombreInput})!",
                                Toast.LENGTH_SHORT
                            ).show()

                            // 5. Entrar directo a la lista principal
                            val intent = Intent(this@InterfazRegistro, InterfazLista::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                            startActivity(intent)
                            finish()
                        }
                    } else {
                        // Obtener el cuerpo exacto del error devuelto por la API
                        val errorBody = response.errorBody()?.string() ?: "Sin detalle"
                        Log.e("API_ERROR", "Código: ${response.code()}, Respuesta: $errorBody")

                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@InterfazRegistro,
                                "Error API (${response.code()}): $errorBody",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    Log.e("API_ERROR", "Excepción al conectar", e)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@InterfazRegistro,
                            "Error de conexión con la API: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

        btnCancelar.setOnClickListener {
            finish()
        }
    }
}