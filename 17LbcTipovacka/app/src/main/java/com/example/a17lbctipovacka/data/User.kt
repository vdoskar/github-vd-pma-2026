package com.example.a17lbctipovacka.data

import com.google.firebase.firestore.DocumentSnapshot

/** Hráč tipovačky. ID dokumentu je stejné jako ID účtu ve Firebase Authentication. */
data class User(
    val id: String,
    val nick: String,
    val role: String,
    val powerPlayRounds: List<String> // ID kol, ve kterých hráč zapnul power-play
) {
    val isAdmin: Boolean get() = role == ROLE_ADMIN

    companion object {
        const val ROLE_PLAYER = "player"
        const val ROLE_ADMIN = "admin"

        /** Převede dokument z Firestore na objekt. Chybějící pole nahradí výchozí hodnotou. */
        fun from(document: DocumentSnapshot): User {
            val rounds = document.get("powerPlayRounds") as? List<*> ?: emptyList<Any>()
            return User(
                id = document.id,
                nick = document.getString("nick").orEmpty(),
                role = document.getString("role") ?: ROLE_PLAYER,
                powerPlayRounds = rounds.map { it.toString() }
            )
        }
    }
}
