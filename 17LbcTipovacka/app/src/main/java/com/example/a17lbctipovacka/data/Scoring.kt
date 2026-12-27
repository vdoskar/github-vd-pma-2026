package com.example.a17lbctipovacka.data

/** Výpočet bodů podle pravidel tipovačky. Jen počítá, s databází nepracuje. */
object Scoring {
    const val MAX_POWER_PLAYS = 4
    const val MAX_BENCHES = 5
    const val SCORERS_COUNT = 3

    private const val WINNER_POINTS = 5
    private const val DIFFERENCE_POINTS = 2
    private const val TEAM_GOALS_POINTS = 1
    private const val EXACT_POINTS = 8
    private const val GOAL_POINTS = 5
    private const val ASSIST_POINTS = 2

    /** Body za tip výsledku jednoho zápasu, nejvýš 8. */
    fun matchPoints(tipHome: Int, tipAway: Int, match: Match): Int {
        // Dokud není zadané skóre, není za co dát body
        val home = match.homeScore ?: return 0
        val away = match.awayScore ?: return 0

        if (tipHome == home && tipAway == away) return EXACT_POINTS

        var points = 0
        val tipDifference = tipHome - tipAway
        val difference = home - away
        // Stejné znaménko rozdílu znamená stejného vítěze
        if ((tipDifference > 0) == (difference > 0)) points += WINNER_POINTS
        if (tipDifference == difference) points += DIFFERENCE_POINTS
        // Oba počty gólů najednou trefit nejde, to by byl přesný výsledek
        if (tipHome == home || tipAway == away) points += TEAM_GOALS_POINTS
        return points
    }

    /** Za každý gól tipovaného hráče 5 bodů a za každou asistenci 2. */
    fun scorerPoints(scorers: List<String>, goals: Map<String, Int>, assists: Map<String, Int>): Int {
        var points = 0
        for (id in scorers) {
            points += (goals[id] ?: 0) * GOAL_POINTS
            points += (assists[id] ?: 0) * ASSIST_POINTS
        }
        return points
    }
}
