package com.example.simarropop.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "articulos")
data class ArticuloEntity(

    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "descripcion") val descripcion: String,
    @ColumnInfo(name = "ubicacion") val ubicacion: String,
    @ColumnInfo(name = "etiquetas") val etiquetas: String,
    @ColumnInfo(name = "imagen") val imagen: String?,
    @ColumnInfo(name = "precio") val precio: Int,
    @ColumnInfo(name = "antiguedad_producto") val antiguedadProducto: String,
    @ColumnInfo(name = "id_categoria") val idCategoria: Int,
    @ColumnInfo(name = "id_usuario") val idUsuario: Int

) : Serializable
