package com.example.simarropop.api

import com.google.gson.annotations.SerializedName

data class ArticuloRequestDto(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("descricion") val descripcion: String,
    @SerializedName("ubicacion") val ubicacion: String,
    @SerializedName("etiquetas") val etiquetas: String,
    @SerializedName("Image") val image: String?,
    @SerializedName("precio") val precio: Int,
    @SerializedName("antiguetatProducto") val antiguetatProducto: String, // Formato dd/MM/yyyy
    @SerializedName("idCategoria") val idCategoria: Int,
    @SerializedName("idUsuario") val idUsuario: Int
)
