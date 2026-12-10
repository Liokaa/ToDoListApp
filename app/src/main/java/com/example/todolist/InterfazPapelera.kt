package com.example.todolist

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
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
import database.Tarea
import kotlinx.coroutines.launch

class InterfazPapelera : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var rvPapelera: RecyclerView
    private lateinit var etBuscar: EditText
    private lateinit var adapter: PapeleraAdapter
    private lateinit var drawerLayout: DrawerLayout

    private var idUsuarioLogueado: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_interfaz_papelera)

        db = AppDatabase.getDatabase(this)

        val prefs = getSharedPreferences("MiSesionApp", Context.MODE_PRIVATE)
        idUsuarioLogueado = prefs.getInt("ID_USUARIO_LOGUEADO", -1)

        drawerLayout = findViewById(R.id.drawerLayout)
        val btnBurguer = findViewById<MaterialToolbar>(R.id.Burguer)
        val btnPapeleraIcon = findViewById<ImageView>(R.id.btnUsuario)
        val navigationView = findViewById<NavigationView>(R.id.navigationView)

        rvPapelera = findViewById(R.id.rvPapelera)
        etBuscar = findViewById(R.id.etBuscar)

        rvPapelera.layoutManager = LinearLayoutManager(this)
        adapter = PapeleraAdapter(
            listaTareas = emptyList(),
            onItemClick = { tarea ->
                mostrarDialogoRestaurar(tarea)
            },
            onDeleteClick = { tarea ->
                eliminarDefinitivamente(tarea)
            }
        )
        rvPapelera.adapter = adapter

        btnBurguer.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }
        btnBurguer.setNavigationOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_calendario -> {
                    startActivity(Intent(this, InterfazCalendario::class.java))
                }
                R.id.nav_categoria -> {
                    startActivity(Intent(this, InterfazCategoria::class.java))
                }
                R.id.nav_usuario -> {
                    startActivity(Intent(this, InterfazUsuario::class.java))
                }
                R.id.nav_papelera -> { }
                else -> {
                    startActivity(Intent(this, InterfazLista::class.java))
                }
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        btnPapeleraIcon.setOnClickListener {
            Toast.makeText(this, getString(R.string.you_are_in_trash), Toast.LENGTH_SHORT).show()
        }

        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filtrarPapelera(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        cargarTareasPapelera()
    }

    override fun onResume() {
        super.onResume()
        cargarTareasPapelera()
    }

    private fun cargarTareasPapelera() {
        lifecycleScope.launch {
            if (idUsuarioLogueado != -1) {
                val tareasEnPapelera = db.tareaDao().obtenerPapeleraDeUsuario(idUsuarioLogueado)
                adapter.actualizarLista(tareasEnPapelera)
            }
        }
    }

    private fun filtrarPapelera(query: String) {
        lifecycleScope.launch {
            if (idUsuarioLogueado != -1) {
                val tareasEnPapelera = db.tareaDao().obtenerPapeleraDeUsuario(idUsuarioLogueado)
                if (query.isBlank()) {
                    adapter.actualizarLista(tareasEnPapelera)
                } else {
                    val filtradas = tareasEnPapelera.filter {
                        it.titulo.contains(query, ignoreCase = true) ||
                                it.descripcion.contains(query, ignoreCase = true)
                    }
                    adapter.actualizarLista(filtradas)
                }
            }
        }
    }

    private fun mostrarDialogoRestaurar(tarea: Tarea) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.restore_task_title))
            .setMessage(getString(R.string.restore_task_msg, tarea.titulo))
            .setPositiveButton(getString(R.string.restore)) { _, _ ->
                lifecycleScope.launch {
                    val tareaRestaurada = tarea.copy(enPapelera = false)
                    db.tareaDao().actualizarTarea(tareaRestaurada)
                    cargarTareasPapelera()
                    Toast.makeText(this@InterfazPapelera, getString(R.string.task_restored), Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun eliminarDefinitivamente(tarea: Tarea) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete_permanent_title))
            .setMessage(getString(R.string.delete_permanent_msg, tarea.titulo))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    db.tareaDao().eliminarDefinitivo(tarea)

                    // Llamada DELETE a la API
                    try {
                        val targetApiId = tarea.apiId ?: tarea.id.toString()
                        com.example.todolist.api.dto.RetrofitClient.api.deleteTask(targetApiId)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        cargarTareasPapelera()
                        Toast.makeText(this@InterfazPapelera, getString(R.string.task_deleted_permanently), Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }
}