package com.example.miagendaproyectoandroid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * Tests de la agenda con la base de datos SQLite real (Robolectric la ejecuta en la JVM,
 * sin emulador). Cubren crear y eliminar contactos.
 */
@RunWith(RobolectricTestRunner::class)
class AgendaRepositoryTest {

    private lateinit var repo: AgendaRepository

    @Before
    fun preparar() {
        // La agenda usa un singleton: se descarta para que cada test abra una base de datos nueva
        val campo = AgendaDbHelper::class.java.getDeclaredField("instancia")
        campo.isAccessible = true
        campo.set(null, null)

        repo = SqliteAgendaRepository(RuntimeEnvironment.getApplication())
    }

    private fun todos(): List<Contacto> {
        var lista: List<Contacto> = emptyList()
        repo.obtenerTodos({ lista = it }, { fail(it) })
        return lista
    }

    private fun crear(contacto: Contacto) {
        var guardado = false
        repo.guardar(contacto, { guardado = true }, { fail(it) })
        assertTrue("guardar debe llamar a onOk", guardado)
    }

    private fun eliminar(id: String) {
        var eliminado = false
        repo.eliminar(id, { eliminado = true }, { fail(it) })
        assertTrue("eliminar debe llamar a onOk", eliminado)
    }

    // ---------- Crear un contacto ----------

    @Test
    fun crearContacto_loGuardaConSusDatos() {
        crear(
            Contacto(
                nombre = "Ana Perez",
                telefono = "600111222",
                email = "ana@mail.com",
                categoria = "Amigos",
                favorito = true,
                notas = "Companera de clase"
            )
        )

        val lista = todos()
        assertEquals(2, lista.size)
        val guardado = lista[0]
        assertTrue("debe tener un id asignado", guardado.id.isNotEmpty())
        assertEquals("Ana Perez", guardado.nombre)
        assertEquals("600111222", guardado.telefono)
        assertEquals("ana@mail.com", guardado.email)
        assertEquals("Amigos", guardado.categoria)
        assertTrue(guardado.favorito)
        assertEquals("Companera de clase", guardado.notas)
    }

    @Test
    fun crearContacto_sinEmailNiNotas_losGuardaComoNulos() {
        crear(Contacto(nombre = "Luis", telefono = "600333444"))

        val guardado = todos().single()
        assertNull(guardado.email)
        assertNull(guardado.notas)
        assertEquals("Otros", guardado.categoria)
        assertEquals(false, guardado.favorito)
    }

    @Test
    fun crearVariosContactos_leAsignaIdsDistintos() {
        crear(Contacto(nombre = "Ana", telefono = "600111222"))
        crear(Contacto(nombre = "Beto", telefono = "600555666"))

        val lista = todos()
        assertEquals(2, lista.size)
        assertNotEquals(lista[0].id, lista[1].id)
    }

    // ---------- Eliminar un contacto ----------

    @Test
    fun eliminarContacto_loBorraDeLaAgenda() {
        crear(Contacto(nombre = "Ana", telefono = "600111222"))
        val id = todos().single().id

        eliminar(id)

        assertTrue(todos().isEmpty())
    }

    @Test
    fun eliminarContacto_soloBorraElIndicado() {
        crear(Contacto(nombre = "Ana", telefono = "600111222"))
        crear(Contacto(nombre = "Beto", telefono = "600555666"))
        val ana = todos().first { it.nombre == "Ana" }

        eliminar(ana.id)

        val restantes = todos()
        assertEquals(1, restantes.size)
        assertEquals("Beto", restantes[0].nombre)
    }

    @Test
    fun eliminarContacto_conIdInexistente_noFallaNiBorraNada() {
        crear(Contacto(nombre = "Ana", telefono = "600111222"))

        eliminar("9999")

        assertEquals(1, todos().size)
    }

    @Test
    fun buscarContacto_filtraPorNombre() {
        crear(Contacto(nombre = "Ana", telefono = "600111222"))
        crear(Contacto(nombre = "Beto", telefono = "600555666"))

        var encontrados: List<Contacto> = emptyList()
        repo.buscar("be", { encontrados = it }, { fail(it) })

        assertEquals(listOf("Beto"), encontrados.map { it.nombre })
    }
}
