package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.KasaDatabase
import com.example.data.KasaRepository

class KasaApplication : Application() {

    // lazy-init database and repository when they are first needed
    val database: KasaDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            KasaDatabase::class.java,
            "kasa_secured_db"
        )
        .fallbackToDestructiveMigration() // safe for rapid prototyping updates
        .build()
    }

    val repository: KasaRepository by lazy {
        KasaRepository(database.kasaDao())
    }
}
