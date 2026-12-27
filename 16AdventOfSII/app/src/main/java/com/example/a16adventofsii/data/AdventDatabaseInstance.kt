package com.example.a16adventofsii.data

import android.content.Context
import androidx.room3.Room

/** Jediná instance databáze pro celou aplikaci (podle wiki 009). */
object AdventDatabaseInstance {

    // @Volatile znamená, že změnu proměnné hned vidí všechna vlákna
    @Volatile
    private var INSTANCE: AdventDatabase? = null

    /** Vrátí instanci databáze. Pokud ještě neexistuje, vytvoří ji. */
    fun getDatabase(context: Context): AdventDatabase {
        // synchronized pustí dovnitř jen jedno vlákno, aby databáze nevznikla dvakrát
        return INSTANCE ?: synchronized(this) {
            INSTANCE?.let { return@synchronized it }

            val instance = Room.databaseBuilder(
                context.applicationContext,
                AdventDatabase::class.java,
                "advent_database"
            ).build()
            INSTANCE = instance
            instance
        }
    }
}
