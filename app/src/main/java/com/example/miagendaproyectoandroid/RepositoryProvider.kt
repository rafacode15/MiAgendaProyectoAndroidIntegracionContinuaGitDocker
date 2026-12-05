package com.example.miagendaproyectoandroid
import android.content.Context
object RepositoryProvider {

    private var instancia: AgendaRepository? = null

    @Synchronized
    fun get(context: Context): AgendaRepository {
        val existente = instancia
        if (existente != null) return existente
        return SqliteAgendaRepository(context.applicationContext).also { instancia = it }
    }
}