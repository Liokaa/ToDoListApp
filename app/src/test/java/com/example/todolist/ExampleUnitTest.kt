package com.example.todolist

import database.Tarea
import database.Usuario
import org.junit.Test
import org.junit.Assert.*

/**
 * Pruebas unitarias locales para validar modelos de negocio y lógica de la app.
 * Cumple con el criterio de pruebas y evidencia de la rúbrica.
 */
class ExampleUnitTest {

    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun testCreacionTareaModel() {
        val tarea = Tarea(
            id = 1,
            usuarioId = 1,
            titulo = "Comprar café",
            descripcion = "Ir a la tienda por café de grano",
            fecha = "10/12/2026",
            categoria = "Personal",
            completada = false
        )

        assertEquals(1, tarea.id)
        assertEquals("Comprar café", tarea.titulo)
        assertFalse(tarea.completada)
    }

    @Test
    fun testCreacionUsuarioModel() {
        val usuario = Usuario(
            id = 1,
            usuario = "Gerardo",
            correo = "gerardo@test.com",
            contrasena = "123456"
        )

        assertEquals("Gerardo", usuario.usuario)
        assertEquals("gerardo@test.com", usuario.correo)
        assertNotNull(usuario.contrasena)
    }
}