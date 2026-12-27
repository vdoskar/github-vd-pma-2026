package com.example.a16adventofsii.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

/** Přístup k tabulce s postupem, stejný princip jako NoteDao v 09NoteApp. */
@Dao
interface ProgressDao {

    // CREATE - Vloží záznam, když uživatel výzvu poprvé otevře
    @Insert
    suspend fun insert(progress: Progress)

    // READ - Načte postup všech výzev jako Flow, takže se změny projeví na obrazovce samy
    @Query("SELECT * FROM progress_table")
    fun getAllProgress(): Flow<List<Progress>>

    // READ - Postup jednoho dne, null = výzva ještě nebyla otevřená
    @Query("SELECT * FROM progress_table WHERE day = :day")
    suspend fun getProgressByDay(day: Int): Progress?

    // UPDATE - Uloží vyřešení nebo použití nápovědy
    @Update
    suspend fun update(progress: Progress)

    // DELETE - Smaže postup jednoho dne
    @Delete
    suspend fun delete(progress: Progress)
}
