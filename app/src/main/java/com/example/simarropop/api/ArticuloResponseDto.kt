package com.example.simarropop.api

data class ArticuloResponseDto(
    val idUsuario: Int,
    val idCategoria: Int,
    val nombre: String,
    val descricion: String,
    val ubicacion: String,
    val etiquetas: String,
    val image: String?,
    val precio: Int,
    val antiguetatProducto: String
) {
    fun toArticulo(): Articulo {
        return Articulo(
            nombre = nombre,
            descricion = descricion,
            ubicacion = ubicacion,
            etiquetas = etiquetas,
            image = image,
            precio = precio,
            antiguetatProducto = antiguetatProducto,
            idCategoria = idCategoria,
            idUsuario = idUsuario
        )
    }
}
