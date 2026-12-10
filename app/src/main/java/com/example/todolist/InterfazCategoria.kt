package com.example.todolist

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.navigation.NavigationView
import database.AppDatabase
import database.Categoria
import kotlinx.coroutines.launch

class InterfazCategoria : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var rvCategorias: RecyclerView
    private lateinit var adapter: CategoriaAdapter
    private lateinit var etBuscar: EditText
    private lateinit var drawerLayout: DrawerLayout

    private var idUsuarioLogueado: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_interfaz_categoria)

        db = AppDatabase.getDatabase(this)

        val prefs = getSharedPreferences("MiSesionApp", Context.MODE_PRIVATE)
        idUsuarioLogueado = prefs.getInt("ID_USUARIO_LOGUEADO", -1)

        drawerLayout = findViewById(R.id.drawerLayout)
        val tvMenu = findViewById<MaterialToolbar>(R.id.tvMenu)
        val tvUser = findViewById<ImageButton>(R.id.tvUser)
        val navigationView = findViewById<NavigationView>(R.id.navigationView)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAdd)

        etBuscar = findViewById(R.id.etBuscar)
        rvCategorias = findViewById(R.id.rvCategorias)

        rvCategorias.layoutManager = LinearLayoutManager(this)
        adapter = CategoriaAdapter(
            listaCategorias = emptyList(),
            onItemClick = { categoria -> mostrarTareasDeCategoria(categoria) },
            onEditClick = { categoria -> mostrarDialogoEditarCategoria(categoria) },
            onDeleteClick = { categoria -> confirmarEliminarCategoria(categoria) }
        )
        rvCategorias.adapter = adapter

        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                buscarCategoriasEnRoom(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        tvMenu.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }
        tvMenu.setNavigationOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_calendario -> startActivity(Intent(this, InterfazCalendario::class.java))
                R.id.nav_papelera -> startActivity(Intent(this, InterfazPapelera::class.java))
                R.id.nav_categoria -> { }
                R.id.nav_usuario -> startActivity(Intent(this, InterfazUsuario::class.java))
                else -> startActivity(Intent(this, InterfazLista::class.java))
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        tvUser.setOnClickListener {
            startActivity(Intent(this, InterfazUsuario::class.java))
        }

        fabAdd.setOnClickListener {
            mostrarDialogoNuevaCategoria()
        }

        cargarCategorias()
    }

    private fun cargarCategorias() {
        lifecycleScope.launch {
            if (idUsuarioLogueado != -1) {
                val lista = db.categoriaDao().obtenerTodasDeUsuario(idUsuarioLogueado)
                adapter.actualizarLista(lista)
            }
        }
    }

    private fun buscarCategoriasEnRoom(query: String) {
        lifecycleScope.launch {
            if (query.isBlank()) {
                cargarCategorias()
            } else if (idUsuarioLogueado != -1) {
                val listaFiltrada = db.categoriaDao().buscarCategorias(idUsuarioLogueado, query)
                adapter.actualizarLista(listaFiltrada)
            }
        }
    }

    private fun mostrarDialogoNuevaCategoria() {
        val dialogView = layoutInflater.inflate(R.layout.dialogo_nueva_categoria, null)

        val etNombre = dialogView.findViewById<EditText>(R.id.etNombreCategoria)
        val etDescripcion = dialogView.findViewById<EditText>(R.id.etDescripcionCategoria)

        var colorHexSeleccionado = "#C3B1E1"

        val coloresMap = mapOf(
            R.id.c1 to "#C3B1E1", R.id.c2 to "#FDFD96", R.id.c3 to "#F8C8DC",
            R.id.c4 to "#A2DEFF", R.id.c5 to "#B2FBA5", R.id.c6 to "#FFDAC1",
            R.id.c7 to "#E2F0CB", R.id.c8 to "#FFB7B2", R.id.c9 to "#D0F4DE",
            R.id.c10 to "#FCF6BD", R.id.c11 to "#D9C5F2", R.id.c12 to "#B5EAD7"
        )

        coloresMap.forEach { (btnId, hex) ->
            dialogView.findViewById<Button>(btnId)?.setOnClickListener {
                colorHexSeleccionado = hex
                Toast.makeText(this, getString(R.string.color_selected), Toast.LENGTH_SHORT).show()
            }
        }

        val alertDialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton(getString(R.string.save), null)
            .setNegativeButton(getString(R.string.cancel), null)
            .create()

        alertDialog.show()

        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val descripcion = etDescripcion.text.toString().trim()

            if (nombre.isEmpty()) {
                etNombre.error = getString(R.string.name_cannot_be_empty)
                etNombre.requestFocus()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val existentes = db.categoriaDao().obtenerTodasDeUsuario(idUsuarioLogueado)
                val nombreExiste = existentes.any { it.nombre.equals(nombre, ignoreCase = true) }
                if (nombreExiste) {
                    etNombre.error = getString(R.string.category_already_exists)
                    etNombre.requestFocus()
                    return@launch
                }

                val colorUsado = existentes.any { it.colorHex.equals(colorHexSeleccionado, ignoreCase = true) }
                if (colorUsado) {
                    Toast.makeText(this@InterfazCategoria, getString(R.string.color_already_used), Toast.LENGTH_LONG).show()
                    return@launch
                }

                val nuevaCat = Categoria(
                    usuarioId = idUsuarioLogueado,
                    nombre = nombre,
                    descripcion = descripcion,
                    colorHex = colorHexSeleccionado
                )
                db.categoriaDao().insertar(nuevaCat)
                Toast.makeText(this@InterfazCategoria, getString(R.string.category_created, nombre), Toast.LENGTH_SHORT).show()
                cargarCategorias()
                alertDialog.dismiss()
            }
        }
    }

    private fun mostrarDialogoEditarCategoria(categoria: Categoria) {
        val dialogView = layoutInflater.inflate(R.layout.dialogo_nueva_categoria, null)
        val etNombre = dialogView.findViewById<EditText>(R.id.etNombreCategoria)
        val etDescripcion = dialogView.findViewById<EditText>(R.id.etDescripcionCategoria)

        etNombre.setText(categoria.nombre)
        etDescripcion.setText(categoria.descripcion)

        var colorHexSeleccionado = categoria.colorHex

        val coloresMap = mapOf(
            R.id.c1 to "#C3B1E1", R.id.c2 to "#FDFD96", R.id.c3 to "#F8C8DC",
            R.id.c4 to "#A2DEFF", R.id.c5 to "#B2FBA5", R.id.c6 to "#FFDAC1",
            R.id.c7 to "#E2F0CB", R.id.c8 to "#FFB7B2", R.id.c9 to "#D0F4DE",
            R.id.c10 to "#FCF6BD", R.id.c11 to "#D9C5F2", R.id.c12 to "#B5EAD7"
        )

        coloresMap.forEach { (btnId, hex) ->
            dialogView.findViewById<Button>(btnId)?.setOnClickListener {
                colorHexSeleccionado = hex
            }
        }

        val alertDialog = AlertDialog.Builder(this)
            .setTitle(getString(R.string.edit_category_dialog_title))
            .setView(dialogView)
            .setPositiveButton(getString(R.string.update_button), null)
            .setNegativeButton(getString(R.string.cancel), null)
            .create()

        alertDialog.show()

        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val nuevoNombre = etNombre.text.toString().trim()
            val nuevaDesc = etDescripcion.text.toString().trim()

            if (nuevoNombre.isEmpty()) {
                etNombre.error = getString(R.string.name_cannot_be_empty)
                etNombre.requestFocus()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val existentes = db.categoriaDao().obtenerTodasDeUsuario(idUsuarioLogueado)
                val nombreExisteEnOtra = existentes.any {
                    it.id != categoria.id && it.nombre.equals(nuevoNombre, ignoreCase = true)
                }
                if (nombreExisteEnOtra) {
                    etNombre.error = getString(R.string.category_already_exists)
                    etNombre.requestFocus()
                    return@launch
                }

                val colorUsadoPorOtra = existentes.any {
                    it.id != categoria.id && it.colorHex.equals(colorHexSeleccionado, ignoreCase = true)
                }
                if (colorUsadoPorOtra) {
                    Toast.makeText(this@InterfazCategoria, getString(R.string.color_belongs_to_other), Toast.LENGTH_LONG).show()
                    return@launch
                }

                val catActualizada = categoria.copy(
                    nombre = nuevoNombre,
                    descripcion = nuevaDesc,
                    colorHex = colorHexSeleccionado
                )
                db.categoriaDao().actualizar(catActualizada)
                cargarCategorias()
                Toast.makeText(this@InterfazCategoria, getString(R.string.category_updated), Toast.LENGTH_SHORT).show()
                alertDialog.dismiss()
            }
        }
    }

    private fun confirmarEliminarCategoria(categoria: Categoria) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete_category_dialog_title))
            .setMessage(getString(R.string.delete_category_confirm_msg, categoria.nombre))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                lifecycleScope.launch {
                    db.categoriaDao().eliminar(categoria)
                    cargarCategorias()
                    Toast.makeText(this@InterfazCategoria, getString(R.string.category_deleted), Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun mostrarTareasDeCategoria(categoria: Categoria) {
        lifecycleScope.launch {
            val tareas = db.categoriaDao().obtenerTareasPorCategoria(idUsuarioLogueado, categoria.nombre)
            val listaTextos = if (tareas.isNotEmpty()) {
                tareas.map { "• ${it.titulo}" }.toTypedArray()
            } else {
                arrayOf(getString(R.string.no_tasks_in_category))
            }

            AlertDialog.Builder(this@InterfazCategoria)
                .setTitle(getString(R.string.tasks_in_category, categoria.nombre))
                .setItems(listaTextos, null)
                .setPositiveButton(getString(R.string.accept), null)
                .show()
        }
    }
}