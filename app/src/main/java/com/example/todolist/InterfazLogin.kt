package com.example.todolist

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/* Sensores */
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.appcompat.app.AlertDialog
import database.AppDatabase
import kotlin.math.sqrt


class InterfazLogin : AppCompatActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var lastShakeTime = 0L
    private val shakeThreshold = 25f

    override fun onResume() {
        super.onResume()

        accelerometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_UI
            )
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {

            val x = it.values[0]
            val y = it.values[1]
            val z = it.values[2]

            val acceleration = sqrt(
                x * x + y * y + z * z
            )

            val currentTime = System.currentTimeMillis()

            if (
                acceleration > shakeThreshold &&
                currentTime - lastShakeTime > 1000
            ) {
                lastShakeTime = currentTime

                showShakeConfirmation()
            }
        }
    }

    private fun showShakeConfirmation() {

        AlertDialog.Builder(this)
            .setTitle("¡Movimiento detectado!")
            .setMessage(
                "¿Deseas completar la tarea seleccionada?"
            )
            .setPositiveButton("Completar") { _, _ ->

                // Actualizar la tarea en Room
                // mediante tu TaskRepository.

            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        accelerometer = sensorManager.getDefaultSensor(
            Sensor.TYPE_ACCELEROMETER
        )

        // VERIFICACIÓN DE AUTO-LOGIN
        // Si el usuario ya tiene sesión activa, lo mandamos directo a la pantalla principal
        val prefs = getSharedPreferences("MiSesionApp", Context.MODE_PRIVATE)
        val idUsuarioLogueado = prefs.getInt("ID_USUARIO_LOGUEADO", -1)

        if (idUsuarioLogueado != -1) {
            startActivity(Intent(this, InterfazLista::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_interfaz_login)

        val etUser = findViewById<EditText>(R.id.ingresaUsuario)
        val etPassword = findViewById<EditText>(R.id.Password)
        val btnLogin = findViewById<View>(R.id.btnLogin)
        val btnRegister = findViewById<View>(R.id.btnRegister)
        val btnGoogle = findViewById<ImageView>(R.id.btnGoogle)
        val btnFacebook = findViewById<ImageView>(R.id.btnFacebook)
        val btnInstagram = findViewById<ImageView>(R.id.btnInstagram)

        val db = AppDatabase.getDatabase(this)

        btnLogin.setOnClickListener {
            val userOrEmail = etUser.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (userOrEmail.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Ingresa tu usuario y contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch(Dispatchers.IO) {
                val usuarioEncontrado = db.usuarioDao().login(userOrEmail, pass)
                if (usuarioEncontrado != null) {
                    // Intentar sincronizar API_USER_ID buscando en la lista de usuarios de la API si no existe
                    var apiUserId = prefs.getString("API_USER_ID", null)
                    if (apiUserId == null) {
                        try {
                            val usersResponse = com.example.todolist.api.dto.RetrofitClient.api.getUsers()
                            if (usersResponse.isSuccessful) {
                                val apiUser = usersResponse.body()?.find {
                                    it.email.equals(usuarioEncontrado.correo, ignoreCase = true) ||
                                            it.name.equals(usuarioEncontrado.usuario, ignoreCase = true)
                                }
                                apiUserId = apiUser?.id
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    // 💾 GUARDAR LA SESIÓN DEL USUARIO Y SU API_USER_ID
                    val editor = prefs.edit().putInt("ID_USUARIO_LOGUEADO", usuarioEncontrado.id)
                    if (apiUserId != null) {
                        editor.putString("API_USER_ID", apiUserId)
                    }
                    editor.apply()

                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@InterfazLogin, "¡Bienvenido ${usuarioEncontrado.usuario}!", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@InterfazLogin, InterfazLista::class.java)
                        startActivity(intent)
                        finish()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@InterfazLogin, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        btnRegister.setOnClickListener {
            val intent = Intent(this, InterfazRegistro::class.java)
            startActivity(intent)
        }

        btnGoogle.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            startActivity(intent)
        }

        btnFacebook.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com"))
            startActivity(intent)
        }

        btnInstagram.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com"))
            startActivity(intent)
        }
    }
}