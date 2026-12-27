package com.example.a17lbctipovacka.data

import com.google.firebase.firestore.DocumentSnapshot

/** Body jednoho hráče za jedno vyhodnocené kolo, rozepsané podle částí tipu. */
data class Result(
    val userId: String,
    val roundId: String,
    val roundNumber: Int,
    val mainPoints: Int,
    val scorerPoints: Int,
    val secondPoints: Int,
    val questionPoints: Int,
    val total: Int,
    val powerPlay: Boolean, // body se zdvojnásobily
    val bench: Boolean      // hráč netipoval a dostal průměr
) {
    fun toMap() = mapOf(
        "userId" to userId,
        "roundId" to roundId,
        "roundNumber" to roundNumber,
        "mainPoints" to mainPoints,
        "scorerPoints" to scorerPoints,
        "secondPoints" to secondPoints,
        "questionPoints" to questionPoints,
        "total" to total,
        "powerPlay" to powerPlay,
        "bench" to bench
    )

    companion object {
        fun from(document: DocumentSnapshot) = Result(
            userId = document.getString("userId").orEmpty(),
            roundId = document.getString("roundId").orEmpty(),
            roundNumber = document.getLong("roundNumber")?.toInt() ?: 0,
            mainPoints = document.getLong("mainPoints")?.toInt() ?: 0,
            scorerPoints = document.getLong("scorerPoints")?.toInt() ?: 0,
            secondPoints = document.getLong("secondPoints")?.toInt() ?: 0,
            questionPoints = document.getLong("questionPoints")?.toInt() ?: 0,
            total = document.getLong("total")?.toInt() ?: 0,
            powerPlay = document.getBoolean("powerPlay") ?: false,
            bench = document.getBoolean("bench") ?: false
        )
    }
}
