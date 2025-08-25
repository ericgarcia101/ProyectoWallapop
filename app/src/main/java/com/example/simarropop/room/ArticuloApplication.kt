package com.example.simarropop.room


import android.app.Application
import androidx.room.Room

class ArticuloApplication : Application() {
    companion object {
        lateinit var database: ArticuloDatabase
    }

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            this,
            ArticuloDatabase::class.java,
            "ArticuloDatabase"
        ).build()
    }
}
