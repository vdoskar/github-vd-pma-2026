package com.example.a17lbctipovacka.data

import kotlin.random.Random

/**
 * Ukázková sezóna pro předvedení aplikace. Zápasy, výsledky a soupiska jsou skutečné (Schedule),
 * hráči tipovačky, jejich tipy a střelci gólů jsou smyšlení.
 */
object DemoData {
    private const val PREFIX = "demo_" // podle začátku ID se ukázková data poznají při mazání
    private const val LIBEREC = "Bílí Tygři Liberec"

    private val nicks = listOf(
        "ModráČára", "PukVSíti", "KotelSever", "ZlatáHelma", "TřetíTřetina", "LedováLída", "BrankářBob"
    )

    // Kola, ve kterých správce v ukázce použil power-play a ve kterých zapomněl tipovat
    private val myPowerPlays = listOf(9, 23)
    private val myMissedRounds = listOf(6, 18)

    /** @return false, když už v databázi nějaká kola nebo soupiska jsou */
    suspend fun create(): Boolean {
        if (!Db.await(Db.rounds.get()).isEmpty || !Db.await(Db.skaters.get()).isEmpty) return false

        // 1. Smyšlení hráči a soupiska
        val people = Db.firestore.batch()
        for ((index, nick) in nicks.withIndex()) {
            people.set(
                Db.users.document(PREFIX + index),
                mapOf("nick" to nick, "role" to User.ROLE_PLAYER, "powerPlayRounds" to emptyList<String>())
            )
        }
        for ((index, skater) in Schedule.skaters.withIndex()) {
            people.set(
                Db.skaters.document(PREFIX + index),
                mapOf(
                    "number" to skater.substringBefore(" ").toInt(),
                    "name" to skater.substringAfter(" "),
                    "photo" to ""
                )
            )
        }
        people.update(Db.users.document(Db.myId), "powerPlayRounds", myPowerPlays.map { PREFIX + it })
        Db.await(people.commit())

        // 2. Losování, hrají i skutečné účty
        val rounds = Schedule.rounds()
        val playerIds = Db.await(Db.users.get()).documents.map { it.id }
        Draw.save(playerIds, rounds.size)

        // 3. Kola s tipy. Odehraná kola hned vyhodnotí stejná funkce, jakou používá správce.
        for (round in rounds) {
            val played = round.mainMatch.homeScore != null
            val questionPoints = saveRound(round, playerIds, played)
            if (played) {
                val saved = Round.from(Db.await(Db.rounds.document(PREFIX + round.number).get()))
                val (goals, assists) = randomGoals(round.mainMatch)
                Evaluation.evaluate(
                    saved.copy(
                        mainMatch = round.mainMatch,
                        secondMatch = round.secondMatch,
                        goals = goals,
                        assists = assists
                    ),
                    questionPoints
                )
            }
        }
        return true
    }

    /** Uloží jedno kolo s tipy. Vrátí smyšlené body za doplňující otázku. */
    private suspend fun saveRound(round: Round, playerIds: List<String>, played: Boolean): Map<String, Int> {
        val roundId = PREFIX + round.number
        val hasQuestion = round.number % 3 == 0 // otázka je jen v každém třetím kole
        val questionPoints = mutableMapOf<String, Int>()
        val batch = Db.firestore.batch()
        batch.set(
            Db.rounds.document(roundId),
            mapOf(
                "number" to round.number,
                "start" to round.start,
                "deadline" to round.deadline,
                "mainHome" to round.mainMatch.home,
                "mainAway" to round.mainMatch.away,
                "secondHome" to round.secondMatch.home,
                "secondAway" to round.secondMatch.away,
                "question" to if (hasQuestion) "Kolik střel na branku bude mít Liberec?" else "",
                "questionPoints" to if (hasQuestion) 5 else 0,
                "evaluated" to false
            )
        )
        for ((index, playerId) in playerIds.withIndex()) {
            val mine = playerId == Db.myId
            // Za skutečné účty se tipy nevymýšlejí. Výjimka je správce, a to jen u odehraných kol.
            if (!playerId.startsWith(PREFIX) && !(mine && played)) continue
            // Občas někdo zapomene tipovat, aby byla vidět střídačka
            if (if (mine) round.number in myMissedRounds else (index + round.number) % 11 == 0) continue

            val tip = randomTip(playerId, round, hasQuestion)
            batch.set(Db.tips(roundId).document(playerId), tip.toMap())
            if (hasQuestion) questionPoints[playerId] = listOf(0, 0, 0, 2, 5).random()
        }
        Db.await(batch.commit())
        return questionPoints
    }

    /** Smaže všechno ukázkové a celé losování. Skutečné účty zůstanou. */
    suspend fun delete() {
        for (document in Db.await(Db.rounds.get()).documents) {
            if (document.id.startsWith(PREFIX)) Evaluation.deleteRound(Round.from(document))
        }
        val batch = Db.firestore.batch()
        val documents = Db.await(Db.users.get()).documents + Db.await(Db.skaters.get()).documents
        for (document in documents) {
            if (document.id.startsWith(PREFIX)) batch.delete(document.reference)
        }
        for (duel in Db.await(Db.duels.get()).documents) batch.delete(duel.reference)
        Db.await(batch.commit())
    }

    private fun randomTip(playerId: String, round: Round, hasQuestion: Boolean): Tip {
        val (mainHome, mainAway) = randomScore(round.mainMatch)
        val (secondHome, secondAway) = randomScore(round.secondMatch)
        val scorers = mutableListOf<String>()
        while (scorers.size < Scoring.SCORERS_COUNT) {
            val skater = randomSkater()
            if (skater !in scorers) scorers.add(skater) // stejný hráč nesmí být v tipu dvakrát
        }
        val mine = playerId == Db.myId
        return Tip(
            userId = playerId,
            mainHome = mainHome,
            mainAway = mainAway,
            secondHome = secondHome,
            secondAway = secondAway,
            scorers = scorers,
            answer = if (hasQuestion) Random.nextInt(20, 40).toString() else "",
            powerPlay = if (mine) round.number in myPowerPlays else Random.nextInt(8) == 0
        )
    }

    /** Tip skóre bez remízy. U odehraného zápasu se občas trefí přesně, aby body vypadaly uvěřitelně. */
    private fun randomScore(match: Match): Pair<Int, Int> {
        if (match.homeScore != null && match.awayScore != null && Random.nextInt(8) == 0) {
            return Pair(match.homeScore, match.awayScore)
        }
        val home = Random.nextInt(1, 6)
        val away = Random.nextInt(1, 5)
        return if (home == away) Pair(home + 1, away) else Pair(home, away)
    }

    /** ID náhodného hokejisty, útočníci padají častěji než obránci. */
    private fun randomSkater(): String {
        val index =
            if (Random.nextInt(4) == 0) Random.nextInt(0, Schedule.DEFENDERS)
            else Random.nextInt(Schedule.DEFENDERS, Schedule.skaters.size)
        return PREFIX + index
    }

    /** Rozdělí góly Liberce mezi hokejisty. Vrátí počty gólů a počty asistencí. */
    private fun randomGoals(match: Match): Pair<Map<String, Int>, Map<String, Int>> {
        val count = (if (match.home == LIBEREC) match.homeScore else match.awayScore) ?: 0
        val goals = mutableMapOf<String, Int>()
        val assists = mutableMapOf<String, Int>()
        repeat(count) {
            val scorer = randomSkater()
            goals[scorer] = (goals[scorer] ?: 0) + 1
            val assistant = randomSkater()
            // Na vlastní gól si hráč nahrát nemůže
            if (assistant != scorer) assists[assistant] = (assists[assistant] ?: 0) + 1
        }
        return Pair(goals, assists)
    }
}
