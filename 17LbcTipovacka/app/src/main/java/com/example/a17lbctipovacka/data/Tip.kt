package com.example.a17lbctipovacka.data

import com.google.firebase.firestore.DocumentSnapshot

/** Tip jednoho hráče na jedno kolo. ID dokumentu je ID hráče, takže každý má v kole jen jeden tip. */
data class Tip(
    val userId: String,
    val mainHome: Int,
    val mainAway: Int,
    val secondHome: Int,
    val secondAway: Int,
    val scorers: List<String>, // ID tří tipovaných střelců
    val answer: String,
    val powerPlay: Boolean
) {
    /** Podoba, ve které se tip ukládá do Firestore. */
    fun toMap() = mapOf(
        "mainHome" to mainHome,
        "mainAway" to mainAway,
        "secondHome" to secondHome,
        "secondAway" to secondAway,
        "scorers" to scorers,
        "answer" to answer,
        "powerPlay" to powerPlay
    )

    companion object {
        fun from(document: DocumentSnapshot): Tip {
            val scorers = document.get("scorers") as? List<*> ?: emptyList<Any>()
            return Tip(
                userId = document.id,
                mainHome = document.getLong("mainHome")?.toInt() ?: 0,
                mainAway = document.getLong("mainAway")?.toInt() ?: 0,
                secondHome = document.getLong("secondHome")?.toInt() ?: 0,
                secondAway = document.getLong("secondAway")?.toInt() ?: 0,
                scorers = scorers.map { it.toString() },
                answer = document.getString("answer").orEmpty(),
                powerPlay = document.getBoolean("powerPlay") ?: false
            )
        }
    }
}
