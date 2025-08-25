package com.example.simarropop.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ArticuloDAO {

        @Query("SELECT * FROM articulos WHERE nombre = :nombre LIMIT 1")
        fun getArticuloPorNombre(nombre: String): ArticuloEntity?

        @Query("DELETE FROM articulos WHERE nombre = :nombre")
        fun deleteArticuloPorNombre(nombre: String)

        @Query("SELECT * FROM articulos")
        fun getAllArticulos(): MutableList<ArticuloEntity>

        @Insert
        fun addArticulo(articuloEntity: ArticuloEntity)
}



