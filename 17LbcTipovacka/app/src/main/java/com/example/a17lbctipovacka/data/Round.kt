package com.example.a17lbctipovacka.data

import com.google.firebase.firestore.DocumentSnapshot
import java.util.Calendar
import java.util.Date

/** Jeden zápas. Skóre je null, dokud ho správce nezadá. */
data class Match(
    val home: String,
    val away: String,
    val homeScore: Int?,
    val awayScore: Int?
) {
    val title: String get() = "$home - $away"
}

/** Kolo tipovačky: zápas Liberce, druhý zápas, doplňující otázka a po odehrání i výsledky. */
data class Round(
    val id: String,
    val number: Int,
    val start: Date,
    val deadline: Date,
    val mainMatch: Match,
    val secondMatch: Match,
    val question: String,          // prázdné = kolo je bez doplňující otázky
    val questionPoints: Int,       // nejvyšší počet bodů za otázku
    val goals: Map<String, Int>,   // ID hokejisty a počet jeho gólů
    val assists: Map<String, Int>, // ID hokejisty a počet jeho asistencí
    val evaluated: Boolean
) {
    /** Po uzávěrce se už netipuje a jsou vidět tipy ostatních. */
    val isClosed: Boolean get() = Date().after(deadline)

    companion object {
        /** Uzávěrka podle pravidel: den před zápasem ve 22:00. */
        fun defaultDeadline(start: Date): Date {
            val calendar = Calendar.getInstance()
            calendar.time = start
            calendar.add(Calendar.DAY_OF_MONTH, -1)
            calendar.set(Calendar.HOUR_OF_DAY, 22)
            calendar.set(Calendar.MINUTE, 0)
            return calendar.time
        }

        /**
         * Kolo, které se má ukázat jako první: otevřené s nejbližší uzávěrkou.
         * Podle čísla to nejde, protože odložené zápasy se hrají v jiném pořadí.
         */
        fun current(rounds: List<Round>): Round? =
            rounds.filter { !it.isClosed }.minByOrNull { it.deadline } ?: rounds.maxByOrNull { it.deadline }

        fun from(document: DocumentSnapshot) = Round(
            id = document.id,
            number = document.getLong("number")?.toInt() ?: 0,
            start = document.getDate("start") ?: Date(0),
            deadline = document.getDate("deadline") ?: Date(0),
            mainMatch = matchFrom(document, "main"),
            secondMatch = matchFrom(document, "second"),
            question = document.getString("question").orEmpty(),
            questionPoints = document.getLong("questionPoints")?.toInt() ?: 0,
            goals = countsFrom(document, "goals"),
            assists = countsFrom(document, "assists"),
            evaluated = document.getBoolean("evaluated") ?: false
        )

        /** Pole obou zápasů se liší jen začátkem názvu, třeba mainHome a secondHome. */
        private fun matchFrom(document: DocumentSnapshot, prefix: String) = Match(
            home = document.getString(prefix + "Home").orEmpty(),
            away = document.getString(prefix + "Away").orEmpty(),
            homeScore = document.getLong(prefix + "HomeScore")?.toInt(),
            awayScore = document.getLong(prefix + "AwayScore")?.toInt()
        )

        /** Firestore vrací čísla v mapě jako Long, proto se převedou na Int. */
        private fun countsFrom(document: DocumentSnapshot, field: String): Map<String, Int> {
            val source = document.get(field) as? Map<*, *> ?: return emptyMap()
            val counts = mutableMapOf<String, Int>()
            for ((id, count) in source) {
                counts[id.toString()] = (count as Long).toInt()
            }
            return counts
        }
    }
}
