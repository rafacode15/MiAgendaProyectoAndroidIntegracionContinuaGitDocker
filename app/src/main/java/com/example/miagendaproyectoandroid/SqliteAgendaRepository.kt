package com.example.miagendaproyectoandroid

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.SQLException
import com.example.miagendaproyectoandroid.AgendaDbHelper.Companion.C_CATEGORIA
import com.example.miagendaproyectoandroid.AgendaDbHelper.Companion.C_EMAIL
import com.example.miagendaproyectoandroid.AgendaDbHelper.Companion.C_FAVORITO
import com.example.miagendaproyectoandroid.AgendaDbHelper.Companion.C_ID
import com.example.miagendaproyectoandroid.AgendaDbHelper.Companion.C_NOMBRE
import com.example.miagendaproyectoandroid.AgendaDbHelper.Companion.C_NOTAS
import com.example.miagendaproyectoandroid.AgendaDbHelper.Companion.C_TELEFONO
import com.example.miagendaproyectoandroid.AgendaDbHelper.Companion.TABLA
class SqliteAgendaRepository(context: Context) : AgendaRepository {

    private val helper = AgendaDbHelper.getInstance(context)

    private val columnas = "$C_ID, $C_NOMBRE, $C_TELEFONO, $C_EMAIL, $C_CATEGORIA, $C_FAVORITO, $C_NOTAS"

    override fun obtenerTodos(onOk: (List<Contacto>) -> Unit, onError: (String) -> Unit) {
        try {
            onOk(leer(null))
        } catch (e: SQLException) {
            onError("Error de base de datos: ${e.message}")
        }
    }

    override fun buscar(texto: String, onOk: (List<Contacto>) -> Unit, onError: (String) -> Unit) {
        try {
            onOk(leer(texto))
        } catch (e: SQLException) {
            onError("Error de base de datos: ${e.message}")
        }
    }

    override fun obtenerPorId(id: String, onOk: (Contacto?) -> Unit, onError: (String) -> Unit) {
        try {
            val db = helper.readableDatabase
            val contacto = db.rawQuery(
                "SELECT $columnas FROM $TABLA WHERE $C_ID = ?",
                arrayOf(id)
            ).use { c -> if (c.moveToFirst()) contactoDe(c) else null }
            onOk(contacto)
        } catch (e: SQLException) {
            onError("Error de base de datos: ${e.message}")
        }
    }

    override fun guardar(contacto: Contacto, onOk: () -> Unit, onError: (String) -> Unit) {
        try {
            val db = helper.writableDatabase
            val valores = valoresDe(contacto)
            if (contacto.id.isEmpty()) {
                db.insertOrThrow(TABLA, null, valores)
            } else {
                db.update(TABLA, valores, "$C_ID = ?", arrayOf(contacto.id))
            }
            onOk()
        } catch (e: SQLException) {
            onError("No se pudo guardar: ${e.message}")
        }
    }

    override fun eliminar(id: String, onOk: () -> Unit, onError: (String) -> Unit) {
        try {
            val db = helper.writableDatabase
            db.delete(TABLA, "$C_ID = ?", arrayOf(id))
            onOk()
        } catch (e: SQLException) {
            onError("No se pudo eliminar: ${e.message}")
        }
    }
    private fun leer(texto: String?): List<Contacto> {
        val db = helper.readableDatabase
        val sql: String
        val args: Array<String>?
        if (texto.isNullOrEmpty()) {
            sql = "SELECT $columnas FROM $TABLA ORDER BY $C_NOMBRE COLLATE NOCASE"
            args = null
        } else {
            sql = "SELECT $columnas FROM $TABLA WHERE $C_NOMBRE LIKE ? ORDER BY $C_NOMBRE COLLATE NOCASE"
            args = arrayOf("%$texto%")
        }
        return db.rawQuery(sql, args).use { c ->
            val lista = mutableListOf<Contacto>()
            while (c.moveToNext()) {
                lista.add(contactoDe(c))
            }
            lista
        }
    }
    private fun valoresDe(c: Contacto): ContentValues {
        return ContentValues().apply {
            put(C_NOMBRE, c.nombre)
            put(C_TELEFONO, c.telefono)
            put(C_EMAIL, c.email)
            put(C_CATEGORIA, c.categoria)
            put(C_FAVORITO, if (c.favorito) 1 else 0)
            put(C_NOTAS, c.notas)
        }
    }
    private fun contactoDe(c: Cursor): Contacto {
        val id = c.getLong(c.getColumnIndexOrThrow(C_ID))
        val iEmail = c.getColumnIndexOrThrow(C_EMAIL)
        val iNotas = c.getColumnIndexOrThrow(C_NOTAS)
        return Contacto(
            id = id.toString(),
            nombre = c.getString(c.getColumnIndexOrThrow(C_NOMBRE)),
            telefono = c.getString(c.getColumnIndexOrThrow(C_TELEFONO)),
            email = if (c.isNull(iEmail)) null else c.getString(iEmail),
            categoria = c.getString(c.getColumnIndexOrThrow(C_CATEGORIA)),
            favorito = c.getInt(c.getColumnIndexOrThrow(C_FAVORITO)) == 1,
            notas = if (c.isNull(iNotas)) null else c.getString(iNotas)
        )
    }
}
