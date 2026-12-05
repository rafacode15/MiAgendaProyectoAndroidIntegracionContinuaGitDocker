package com.example.miagendaproyectoandroid
data class Contacto(
    val id: String = "",
    val nombre: String,
    val telefono: String,
    val email: String? = null,
    val categoria: String = "Otros",
    val favorito: Boolean = false,
    val notas: String? = null
)