package com.example.a17lbctipovacka.data

import com.google.firebase.firestore.DocumentSnapshot

/** Hokejista ze soupisky, kterého jde tipovat jako střelce. */
data class Skater(
    val id: String,
    val name: String,
    val number: Int,
    val photo: String // zmenšená fotka převedená na text (Base64), prázdné = bez fotky
) {
    /** Popisek do seznamů, například "10 Jan Novák". */
    val label: String get() = "$number $name"

    companion object {
        fun from(document: DocumentSnapshot) = Skater(
            id = document.id,
            name = document.getString("name").orEmpty(),
            number = document.getLong("number")?.toInt() ?: 0,
            photo = document.getString("photo").orEmpty()
        )
    }
}
