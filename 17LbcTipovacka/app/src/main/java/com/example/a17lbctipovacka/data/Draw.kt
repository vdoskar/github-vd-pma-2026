package com.example.a17lbctipovacka.data

import com.google.firebase.firestore.FieldValue

/** Rozlosování hráčů do duelů systémem každý s každým. */
object Draw {

    /**
     * Vytvoří duely pro kola s čísly [rounds].
     * Hráči si představíme kolem stolu: první sedí na místě, ostatní se po každém kole posunou
     * o jedno místo. Proti sobě hrají první s posledním, druhý s předposledním atd.
     * Dvojice se zopakuje, až když spolu hráli všichni.
     */
    fun create(playerIds: List<String>, rounds: List<Int>): List<Duel> {
        val table = playerIds.shuffled().toMutableList()
        // Při lichém počtu přidáme prázdné místo, jeho soupeř má v kole volno
        if (table.size % 2 == 1) table.add("")

        val duels = mutableListOf<Duel>()
        for (round in rounds) {
            for (i in 0 until table.size / 2) {
                val first = table[i]
                val second = table[table.size - 1 - i]
                // Volno zapisujeme vždy na místo hráče B
                val playerA = if (first == "") second else first
                val playerB = if (first == "") first else second
                duels.add(Duel("", round, playerA, playerB, 0, 0, false))
            }
            // Poslední hráč si sedne na druhé místo a ostatní se posunou
            table.add(1, table.removeAt(table.size - 1))
        }
        return duels
    }

    /**
     * Uloží nové rozlosování až do kola [lastRound]. Vyhodnocená kola zůstanou,
     * ostatní se vylosují znovu, i když se kvůli odloženým zápasům hrají v jiném pořadí.
     * @return kolik kol se rozlosovalo
     */
    suspend fun save(playerIds: List<String>, lastRound: Int): Int {
        val oldDuels = Db.await(Db.duels.get()).documents.map { Duel.from(it) }
        val evaluated = Db.await(Db.rounds.whereEqualTo("evaluated", true).get())
            .documents.map { Round.from(it).number }
        val rounds = (1..lastRound).filter { it !in evaluated }

        val toDelete = oldDuels.filter { it.roundNumber !in evaluated }
        val toAdd = create(playerIds, rounds)

        // Jeden batch může mít nejvýš 500 zápisů, proto se dlouhý seznam rozdělí na části
        for (part in toDelete.chunked(BATCH_SIZE)) {
            val batch = Db.firestore.batch()
            for (duel in part) batch.delete(Db.duels.document(duel.id))
            Db.await(batch.commit())
        }
        for (part in toAdd.chunked(BATCH_SIZE)) {
            val batch = Db.firestore.batch()
            for (duel in part) batch.set(Db.duels.document(), duel.toMap())
            Db.await(batch.commit())
        }

        // Změna tohoto dokumentu ostatním telefonům oznámí nové losování
        Db.await(Db.draw.set(mapOf("rounds" to lastRound, "drawnAt" to FieldValue.serverTimestamp())))
        return rounds.size
    }

    private const val BATCH_SIZE = 400
}
