package com.example.simarropop.api

data class Articulo(

    val nombre: String,
    val descricion: String,
    val ubicacion: String,
    val etiquetas: String,
    val image: String?,
    val precio:Int,
    val antiguetatProducto: String,
    val idCategoria:Int,
    val idUsuario:Int

)