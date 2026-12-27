package com.example.a16adventofsii.data

import androidx.room3.Database
import androidx.room3.RoomDatabase

/** Lokální databáze aplikace, má jedinou tabulku s postupem. Implementaci vygeneruje KSP. */
@Database(entities = [Progress::class], version = 1, exportSchema = false)
abstract class AdventDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao
}
