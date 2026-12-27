package com.example.a17lbctipovacka.data

/** Jeden řádek žebříčku. */
data class StandingsRow(
    val userId: String,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val tipPoints: Int = 0 // součet bodů z tipů, rozhoduje při stejném počtu bodů
) {
    /** Výhra v duelu 3 body, remíza 1, prohra 0. */
    val points: Int get() = wins * 3 + draws
}

object Standings {

    /** Sečte vyhodnocené duely a seřadí hráče od nejlepšího. */
    fun season(users: List<User>, duels: List<Duel>): List<StandingsRow> {
        val rows = mutableMapOf<String, StandingsRow>()
        for (user in users) rows[user.id] = StandingsRow(user.id)

        for (duel in duels) {
            if (!duel.evaluated) continue
            val free = duel.playerB == "" // hráč s volnem dostane jen body z tipů
            addDuel(rows, duel.playerA, duel.pointsA, duel.pointsB, free)
            addDuel(rows, duel.playerB, duel.pointsB, duel.pointsA, free)
        }
        // Nejdřív podle bodů, při shodě podle součtu bodů z tipů
        return rows.values.sortedWith(
            compareByDescending<StandingsRow> { it.points }.thenByDescending { it.tipPoints }
        )
    }

    private fun addDuel(
        rows: MutableMap<String, StandingsRow>, userId: String, mine: Int, opponent: Int, free: Boolean
    ) {
        val row = rows[userId] ?: return // volno nebo smazaný hráč
        rows[userId] = row.copy(
            wins = row.wins + if (!free && mine > opponent) 1 else 0,
            draws = row.draws + if (!free && mine == opponent) 1 else 0,
            losses = row.losses + if (!free && mine < opponent) 1 else 0,
            tipPoints = row.tipPoints + mine
        )
    }
}
