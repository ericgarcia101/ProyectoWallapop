package com.example.simarropop.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ArticuloEntity::class], version = 1)
abstract class ArticuloDatabase : RoomDatabase() {
    abstract fun articuloDao(): ArticuloDAO

    companion object {
        @Volatile
        private var INSTANCE: ArticuloDatabase? = null

        fun getInstance(context: Context): ArticuloDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ArticuloDatabase::class.java,
                    "ArticuloDatabase"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}