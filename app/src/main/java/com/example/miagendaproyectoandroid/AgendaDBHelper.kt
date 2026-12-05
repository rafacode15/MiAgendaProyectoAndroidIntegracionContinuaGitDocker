package com.example.miagendaproyectoandroid

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AgendaDbHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val DB_NAME = "agenda.db"
        const val DB_VERSION = 1

        const val TABLA = "contactos"
        const val C_ID = "id"
        const val C_NOMBRE = "nombre"
        const val C_TELEFONO = "telefono"
        const val C_EMAIL = "email"
        const val C_CATEGORIA = "categoria"
        const val C_FAVORITO = "favorito"
        const val C_NOTAS = "notas"

        @Volatile
        private var instancia: AgendaDbHelper? = null

        fun getInstance(context: Context): AgendaDbHelper {
            return instancia ?: synchronized(this) {
                instancia ?: AgendaDbHelper(context.applicationContext).also { instancia = it }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLA (
                $C_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $C_NOMBRE TEXT NOT NULL,
                $C_TELEFONO TEXT NOT NULL,
                $C_EMAIL TEXT,
                $C_CATEGORIA TEXT NOT NULL DEFAULT 'Otros',
                $C_FAVORITO INTEGER NOT NULL DEFAULT 0,
                $C_NOTAS TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA")
        onCreate(db)
    }
}
