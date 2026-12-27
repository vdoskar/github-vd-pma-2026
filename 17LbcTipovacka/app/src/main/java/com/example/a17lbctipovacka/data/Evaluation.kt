package com.example.a17lbctipovacka.data

import com.google.firebase.firestore.FieldValue
import kotlin.math.roundToInt

/**
 * Vyhodnocení kola. Spustí se, když správce uloží výsledek. Spočítá body všech hráčů a duely
 * a uloží je najednou, takže se žebříček všem hned překreslí.
 */
object Evaluation {

    /**
     * @param round kolo s vyplněným skóre, střelci a asistencemi
     * @param questionPoints body za doplňující otázku podle ID hráče
     */
    suspend fun evaluate(round: Round, questionPoints: Map<String, Int>) {
        val tips = Db.await(Db.tips(round.id).get()).documents.map { Tip.from(it) }
        val duels = Db.await(Db.duels.whereEqualTo("roundNumber", round.number).get())
            .documents.map { Duel.from(it) }
        val users = Db.await(Db.users.get()).documents.map { User.from(it) }

        // Kolikrát už hráči použili power-play a střídačku v jiných kolech.
        // Toto kolo se nepočítá, aby šlo výsledek opravit a vyhodnotit znovu.
        val powerPlays = Db.await(Db.results.whereEqualTo("powerPlay", true).get())
            .documents.map { Result.from(it) }.filter { it.roundId != round.id }
        val benches = Db.await(Db.results.whereEqualTo("bench", true).get())
            .documents.map { Result.from(it) }.filter { it.roundId != round.id }

        // Hrají ti, kdo jsou v rozlosování. Bez rozlosování hrají všichni.
        val players =
            if (duels.isEmpty()) users
            else users.filter { user -> duels.any { it.hasPlayer(user.id) } }

        // 1. Hráči, kteří tipovali
        val results = mutableMapOf<String, Result>()
        var sum = 0
        for (tip in tips) {
            if (players.none { it.id == tip.userId }) continue

            val main = Scoring.matchPoints(tip.mainHome, tip.mainAway, round.mainMatch)
            val scorers = Scoring.scorerPoints(tip.scorers, round.goals, round.assists)
            val second = Scoring.matchPoints(tip.secondHome, tip.secondAway, round.secondMatch)
            val question = questionPoints[tip.userId] ?: 0
            val points = main + scorers + second + question
            sum += points // průměr se počítá z bodů před zdvojnásobením

            // Power-play platí jen do vyčerpání limitu, i kdyby ho někdo obešel v aplikaci
            val used = powerPlays.filter { it.userId == tip.userId }.size
            val powerPlay = tip.powerPlay && used < Scoring.MAX_POWER_PLAYS
            results[tip.userId] = Result(
                userId = tip.userId,
                roundId = round.id,
                roundNumber = round.number,
                mainPoints = main,
                scorerPoints = scorers,
                secondPoints = second,
                questionPoints = question,
                total = if (powerPlay) points * 2 else points,
                powerPlay = powerPlay,
                bench = false
            )
        }

        // 2. Hráči bez tipu dostanou průměr (Tygr na střídačce), po vyčerpání limitu 0 bodů
        val average = if (results.isEmpty()) 0 else (sum.toDouble() / results.size).roundToInt()
        for (player in players) {
            if (player.id in results) continue
            val used = benches.filter { it.userId == player.id }.size
            val bench = used < Scoring.MAX_BENCHES
            results[player.id] = Result(
                userId = player.id,
                roundId = round.id,
                roundNumber = round.number,
                mainPoints = 0,
                scorerPoints = 0,
                secondPoints = 0,
                questionPoints = 0,
                total = if (bench) average else 0,
                powerPlay = false,
                bench = bench
            )
        }

        // 3. Zápis. Batch uloží buď všechno, nebo nic, takže nevznikne napůl vyhodnocené kolo.
        val batch = Db.firestore.batch()
        batch.update(
            Db.rounds.document(round.id),
            mapOf(
                "mainHomeScore" to round.mainMatch.homeScore,
                "mainAwayScore" to round.mainMatch.awayScore,
                "secondHomeScore" to round.secondMatch.homeScore,
                "secondAwayScore" to round.secondMatch.awayScore,
                "goals" to round.goals,
                "assists" to round.assists,
                "evaluated" to true
            )
        )
        for (result in results.values) {
            batch.set(Db.result(round.id, result.userId), result.toMap())
        }
        for (duel in duels) {
            batch.update(
                Db.duels.document(duel.id),
                mapOf(
                    "pointsA" to (results[duel.playerA]?.total ?: 0),
                    "pointsB" to (results[duel.playerB]?.total ?: 0),
                    "evaluated" to true
                )
            )
        }
        Db.await(batch.commit())
    }

    /** Smaže kolo i s tipy a body. Duely zůstanou rozlosované, jen se jim vynulují body. */
    suspend fun deleteRound(round: Round) {
        val users = Db.await(Db.users.get()).documents
        val duels = Db.await(Db.duels.whereEqualTo("roundNumber", round.number).get()).documents
        val batch = Db.firestore.batch()
        for (user in users) {
            // Smazání neexistujícího dokumentu není chyba
            batch.delete(Db.tips(round.id).document(user.id))
            batch.delete(Db.result(round.id, user.id))
            // Power-play použitý ve smazaném kole se hráči vrátí
            batch.update(user.reference, "powerPlayRounds", FieldValue.arrayRemove(round.id))
        }
        for (duel in duels) {
            batch.update(duel.reference, mapOf("pointsA" to 0, "pointsB" to 0, "evaluated" to false))
        }
        batch.delete(Db.rounds.document(round.id))
        Db.await(batch.commit())
    }
}
