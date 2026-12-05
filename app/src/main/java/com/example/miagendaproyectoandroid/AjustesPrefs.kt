package com.example.miagendaproyectoandroid
import android.content.Context
import androidx.core.content.edit
class AjustesPrefs(context: Context) {
    companion object {
        const val ORDEN_NOMBRE = "nombre"
        const val ORDEN_CATEGORIA = "categoria"

        private const val PREFS = "ajustes"
        private const val K_ORDEN = "orden"
        private const val K_CONFIRMAR = "confirmar_borrado"
    }
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    var orden: String
        get() = prefs.getString(K_ORDEN, ORDEN_NOMBRE) ?: ORDEN_NOMBRE
        set(valor) {
            prefs.edit { putString(K_ORDEN, valor) }
        }
    var confirmarBorrado: Boolean
        get() = prefs.getBoolean(K_CONFIRMAR, true)
        set(valor) {
            prefs.edit { putBoolean(K_CONFIRMAR, valor) }
        }
}