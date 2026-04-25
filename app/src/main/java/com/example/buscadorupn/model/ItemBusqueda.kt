package com.example.buscadorupn.model

data class ItemBusqueda(
    val id: Int,
    val nombre: String,
    val categoria: String,
    val establecimiento: String,
    val descripcion: String,
    val urlImagen: String, // Nueva
    val latitud: Double,   // Nueva
    val longitud: Double   // Nueva
)
data class UsuarioLogin(
    val correo: String,
    val password: String
)

data class Usuario(
    val id: Int,               // Coincide con el INT de Azure
    val correo: String,        // Coincide con VARCHAR
    val password: String,      // Coincide con VARCHAR
    val nombreCompleto: String // Coincide con nombre_completo en Java
)