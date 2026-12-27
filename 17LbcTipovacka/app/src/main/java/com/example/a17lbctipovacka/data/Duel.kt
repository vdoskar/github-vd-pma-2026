package com.example.a17lbctipovacka.data

import com.google.firebase.firestore.DocumentSnapshot

/** Duel dvou hráčů v jednom kole. Prázdné playerB znamená, že hráč A má volno. */
data class Duel(
    val id: String,
    val roundNumber: Int,
    val playerA: String,
    val playerB: String,
    val pointsA: Int,
    val pointsB: Int,
    val evaluated: Boolean
) {
    fun toMap() = mapOf(
        "roundNumber" to roundNumber,
        "playerA" to playerA,
        "playerB" to playerB,
        "pointsA" to pointsA,
        "pointsB" to pointsB,
        "evaluated" to evaluated
    )

    /** Hraje v tomhle duelu daný hráč? */
    fun hasPlayer(userId: String) = playerA == userId || playerB == userId

    companion object {
        fun from(document: DocumentSnapshot) = Duel(
            id = document.id,
            roundNumber = document.getLong("roundNumber")?.toInt() ?: 0,
            playerA = document.getString("playerA").orEmpty(),
            playerB = document.getString("playerB").orEmpty(),
            pointsA = document.getLong("pointsA")?.toInt() ?: 0,
            pointsB = document.getLong("pointsB")?.toInt() ?: 0,
            evaluated = document.getBoolean("evaluated") ?: false
        )
    }
}
