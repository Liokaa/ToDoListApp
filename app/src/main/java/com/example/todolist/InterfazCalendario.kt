package com.example.todolist

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.CalendarView
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import database.AppDatabase
import kotlinx.coroutines.launch
import java.util.Calendar

// Sensores físicos
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

class InterfazCalendario : AppCompatActivity(), SensorEventListener {

    private lateinit var db: AppDatabase
    private lateinit var rvTareas: RecyclerView
    private lateinit var adapter: TareaAdapter
    private lateinit var calendarView: CalendarView
    private lateinit var tvFechaSeleccionada: TextView
    private lateinit var drawerLayout: DrawerLayout

    private var fechaFiltroActual: String = ""
    private var idUsuarioLogueado: Int = -1

    // Variables de sensores
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var proximitySensor: Sensor? = null
    private var lastShakeTime = 0L
    private var lastProximityTime = 0L
    private val shakeThreshold = 25f

    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        proximitySensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        cargarTareasPorFecha(fechaFiltroActual)
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            when (it.sensor.type) {
                Sensor.TYPE_ACCELEROMETER -> {
                    val x = it.values[0]
                    val y = it.values[1]
                    val z = it.values[2]
                    val acceleration = sqrt(x * x + y * y + z * z)
                    val currentTime = System.currentTimeMillis()
                    if (acceleration > shakeThreshold && currentTime - lastShakeTime > 1000) {
                        lastShakeTime = currentTime
                        showShakeConfirmation()
                    }
                }
                Sensor.TYPE_PROXIMITY -> {
                    val distance = it.values[0]
                    if (distance < (proximitySensor?.maximumRange ?: 5f)) {
                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastProximityTime > 3000) {
                            lastProximityTime = currentTime
                            Toast.makeText(this, "¡Sensor de proximidad activo en Calendario!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun showShakeConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("¡Movimiento detectado (Agitar)!")
            .setMessage("¿Deseas marcar la primera tarea de esta fecha como completada?")
            .setPositiveButton("Completar") { _, _ ->
                lifecycleScope.launch {
                    if (idUsuarioLogueado != -1) {
                        val tareas = db.tareaDao().obtenerPorFecha(idUsuarioLogueado, fechaFiltroActual)
                        if (tareas.isNotEmpty()) {
                            val primera = tareas.first().copy(completada = true)
                            db.tareaDao().actualizarTarea(primera)
                            cargarTareasPorFecha(fechaFiltroActual)
                            Toast.makeText(this@InterfazCalendario, "¡Tarea completada agitando!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_interfaz_calendario)

        // Inicializar sensores
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

        db = AppDatabase.getDatabase(this)

        // 1. Obtener ID del usuario actualmente logueado
        val prefs = getSharedPreferences("MiSesionApp", Context.MODE_PRIVATE)
        idUsuarioLogueado = prefs.getInt("ID_USUARIO_LOGUEADO", -1)

        drawerLayout = findViewById(R.id.drawerLayout)
        val btnBurguer = findViewById<MaterialToolbar>(R.id.Burguer)
        val btnUsuario = findViewById<ImageButton>(R.id.btnUsuario)
        val navigationView = findViewById<NavigationView>(R.id.navigationView)

        calendarView = findViewById(R.id.calendarView2)
        tvFechaSeleccionada = findViewById(R.id.tvFechaSeleccionada)
        rvTareas = findViewById(R.id.rvTareasCalendario)

        rvTareas.layoutManager = LinearLayoutManager(this)

        adapter = TareaAdapter(
            listaTareas = emptyList(),
            onEstadoCambiado = { tareaActualizada ->
                lifecycleScope.launch {
                    db.tareaDao().actualizarTarea(tareaActualizada)
                    cargarTareasPorFecha(fechaFiltroActual)
                }
            },
            onDeleteClicked = { tarea ->
                lifecycleScope.launch {
                    val tareaEnPapelera = tarea.copy(enPapelera = true)
                    db.tareaDao().actualizarTarea(tareaEnPapelera)
                    cargarTareasPorFecha(fechaFiltroActual)
                    Toast.makeText(this@InterfazCalendario, getString(R.string.trash), Toast.LENGTH_SHORT).show()
                }
            },
            onItemClicked = { tarea ->
                Toast.makeText(this, tarea.titulo, Toast.LENGTH_SHORT).show()
            }
        )
        rvTareas.adapter = adapter

        btnBurguer.setNavigationOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        btnUsuario.setOnClickListener {
            startActivity(Intent(this, InterfazUsuario::class.java))
        }

        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_lista -> startActivity(Intent(this, InterfazLista::class.java))
                R.id.nav_papelera -> startActivity(Intent(this, InterfazPapelera::class.java))
                R.id.nav_categoria -> startActivity(Intent(this, InterfazCategoria::class.java))
                R.id.nav_usuario -> startActivity(Intent(this, InterfazUsuario::class.java))
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        // Seleccionar por defecto la fecha de HOY traducida
        val cal = Calendar.getInstance()
        fechaFiltroActual = String.format("%02d/%02d/%d", cal.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR))
        tvFechaSeleccionada.text = getString(R.string.tasks_for_date, fechaFiltroActual)

        // Evento cuando el usuario toca un día en el CalendarView
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            fechaFiltroActual = String.format("%02d/%02d/%d", dayOfMonth, month + 1, year)
            tvFechaSeleccionada.text = getString(R.string.tasks_for_date, fechaFiltroActual)
            cargarTareasPorFecha(fechaFiltroActual)
        }

        cargarTareasPorFecha(fechaFiltroActual)
    }

    private fun cargarTareasPorFecha(fechaStr: String) {
        lifecycleScope.launch {
            if (idUsuarioLogueado != -1) {
                val tareasFiltradas = db.tareaDao().obtenerPorFecha(idUsuarioLogueado, fechaStr)
                adapter.actualizarLista(tareasFiltradas)
            }
        }
    }
}