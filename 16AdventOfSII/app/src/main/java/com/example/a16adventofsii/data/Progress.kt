package com.example.a16adventofsii.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Postup v jedné výzvě = jeden řádek tabulky.
 * Klíčem je číslo dne, proto se na rozdíl od Note v 09NoteApp negeneruje automaticky.
 */
@Entity(tableName = "progress_table")
data class Progress(
    @PrimaryKey val day: Int,
    val solved: Boolean = false,   // je výzva vyřešená?
    val hintUsed: Boolean = false  // použitá nápověda = stříbrná hvězda místo zlaté
)
