package com.example.a17lbctipovacka.data

import com.example.a17lbctipovacka.Ui

/**
 * Skutečný rozpis Bílých Tygrů Liberec v extralize 2026/27 a soupiska bez brankářů.
 * Zdroj: hcbilitygri.cz a hokej.cz, stav k 27. 12. 2026. Druhý zápas je vybraný ze stejného kola,
 * u 2. kola ze stejného dne. Pro 41. kolo žádný odehraný nebyl, proto je vybraný ze 46. kola.
 */
object Schedule {

    // číslo kola|začátek|domácí|hosté|výsledek|druhý zápas domácí|hosté|výsledek
    // Prázdný výsledek znamená, že se zápas k uvedenému dni ještě nehrál.
    private const val ROUNDS = """
1|16.09.2026 17:30|HC Škoda Plzeň|Bílí Tygři Liberec|2:1|Energie Karlovy Vary|HC Oceláři Třinec|0:2
2|13.01.2027 18:00|Bílí Tygři Liberec|HC Vítkovice Ridera||HC Kometa Brno|Motor České Budějovice|
3|20.09.2026 17:00|Bílí Tygři Liberec|Rytíři Kladno|1:3|HC Oceláři Třinec|HC Škoda Plzeň|3:2
4|24.09.2026 18:00|Mountfield HK|Bílí Tygři Liberec|5:2|HC Oceláři Třinec|HC Vítkovice Ridera|8:2
5|27.09.2026 16:30|Bílí Tygři Liberec|HC Oceláři Třinec|1:3|Rytíři Kladno|HC Olomouc|1:4
6|29.09.2026 17:30|HC Verva Litvínov|Bílí Tygři Liberec|5:4|HC Oceláři Třinec|Rytíři Kladno|6:4
7|02.10.2026 18:00|Bílí Tygři Liberec|HC Olomouc|2:0|HC Sparta Praha|Motor České Budějovice|4:2
8|04.10.2026 16:00|BK Mladá Boleslav|Bílí Tygři Liberec|3:5|Energie Karlovy Vary|HC Škoda Plzeň|4:1
9|09.10.2026 18:00|Bílí Tygři Liberec|Energie Karlovy Vary|5:0|HC Škoda Plzeň|Motor České Budějovice|4:1
10|11.10.2026 17:00|Motor České Budějovice|Bílí Tygři Liberec|4:3|HC Sparta Praha|HC Vítkovice Ridera|3:0
11|22.09.2026 18:00|HC Dynamo Pardubice|Bílí Tygři Liberec|4:5|HC Verva Litvínov|Mountfield HK|1:4
12|18.10.2026 17:00|HC Kometa Brno|Bílí Tygři Liberec|3:2|BK Mladá Boleslav|Mountfield HK|4:3
13|23.10.2026 18:00|Bílí Tygři Liberec|HC Sparta Praha|3:1|HC Olomouc|BK Mladá Boleslav|4:2
14|25.10.2026 16:00|Bílí Tygři Liberec|HC Škoda Plzeň|2:0|HC Sparta Praha|HC Olomouc|2:1
15|20.10.2026 17:30|HC Vítkovice Ridera|Bílí Tygři Liberec|3:2|Motor České Budějovice|Mountfield HK|3:0
16|30.10.2026 18:00|Rytíři Kladno|Bílí Tygři Liberec|4:2|HC Škoda Plzeň|HC Oceláři Třinec|4:2
17|01.11.2026 16:00|Bílí Tygři Liberec|Mountfield HK|4:3|HC Dynamo Pardubice|BK Mladá Boleslav|4:0
18|13.11.2026 17:00|HC Oceláři Třinec|Bílí Tygři Liberec|5:2|HC Verva Litvínov|Motor České Budějovice|3:4
19|15.11.2026 16:00|Bílí Tygři Liberec|HC Verva Litvínov|5:1|HC Sparta Praha|Mountfield HK|1:3
20|20.11.2026 18:00|HC Olomouc|Bílí Tygři Liberec|4:2|Motor České Budějovice|HC Sparta Praha|4:6
21|22.11.2026 16:00|Bílí Tygři Liberec|BK Mladá Boleslav|5:2|HC Oceláři Třinec|HC Olomouc|5:3
22|24.11.2026 18:00|Energie Karlovy Vary|Bílí Tygři Liberec|2:5|BK Mladá Boleslav|Rytíři Kladno|2:3
23|16.12.2026 18:00|Bílí Tygři Liberec|Motor České Budějovice|7:0|HC Oceláři Třinec|HC Dynamo Pardubice|2:4
24|29.11.2026 15:00|Bílí Tygři Liberec|HC Dynamo Pardubice|1:3|BK Mladá Boleslav|HC Oceláři Třinec|3:0
25|04.12.2026 18:00|Bílí Tygři Liberec|HC Kometa Brno|2:3|HC Oceláři Třinec|HC Sparta Praha|3:4
26|06.12.2026 16:00|HC Sparta Praha|Bílí Tygři Liberec|1:5|HC Dynamo Pardubice|Rytíři Kladno|3:1
27|18.12.2026 17:30|HC Škoda Plzeň|Bílí Tygři Liberec|4:1|HC Vítkovice Ridera|Rytíři Kladno|8:0
28|20.12.2026 16:00|Bílí Tygři Liberec|HC Vítkovice Ridera|4:1|HC Verva Litvínov|HC Dynamo Pardubice|4:3
29|22.12.2026 18:00|Bílí Tygři Liberec|Rytíři Kladno|3:1|HC Oceláři Třinec|HC Škoda Plzeň|5:2
30|26.12.2026 16:00|Mountfield HK|Bílí Tygři Liberec|1:3|Rytíři Kladno|HC Škoda Plzeň|0:5
31|28.12.2026 18:00|Bílí Tygři Liberec|HC Oceláři Třinec||HC Kometa Brno|HC Dynamo Pardubice|
32|30.12.2026 17:30|HC Verva Litvínov|Bílí Tygři Liberec||BK Mladá Boleslav|HC Škoda Plzeň|
33|03.01.2027 16:00|Bílí Tygři Liberec|HC Olomouc||Rytíři Kladno|Mountfield HK|
34|08.01.2027 17:30|BK Mladá Boleslav|Bílí Tygři Liberec||HC Verva Litvínov|Rytíři Kladno|
35|10.01.2027 16:00|Bílí Tygři Liberec|Energie Karlovy Vary||Rytíři Kladno|BK Mladá Boleslav|
36|15.01.2027 17:30|Motor České Budějovice|Bílí Tygři Liberec||HC Dynamo Pardubice|HC Oceláři Třinec|
37|17.01.2027 16:00|Bílí Tygři Liberec|HC Dynamo Pardubice||HC Vítkovice Ridera|Motor České Budějovice|
38|22.01.2027 18:00|Bílí Tygři Liberec|HC Kometa Brno||Energie Karlovy Vary|HC Verva Litvínov|
39|24.01.2027 16:00|Bílí Tygři Liberec|HC Sparta Praha||Rytíři Kladno|HC Dynamo Pardubice|
40|26.01.2027 18:00|Bílí Tygři Liberec|HC Škoda Plzeň||Mountfield HK|HC Dynamo Pardubice|
41|02.12.2026 17:30|HC Vítkovice Ridera|Bílí Tygři Liberec|3:6|Energie Karlovy Vary|HC Vítkovice Ridera|4:1
42|31.01.2027 16:00|Rytíři Kladno|Bílí Tygři Liberec||Mountfield HK|HC Kometa Brno|
43|02.02.2027 18:00|Bílí Tygři Liberec|Mountfield HK||HC Dynamo Pardubice|BK Mladá Boleslav|
44|05.02.2027 17:00|HC Oceláři Třinec|Bílí Tygři Liberec||HC Verva Litvínov|Motor České Budějovice|
45|07.02.2027 16:00|Bílí Tygři Liberec|HC Verva Litvínov||Motor České Budějovice|HC Dynamo Pardubice|
46|17.02.2027 18:00|HC Olomouc|Bílí Tygři Liberec||Mountfield HK|Rytíři Kladno|
47|19.02.2027 18:00|Bílí Tygři Liberec|BK Mladá Boleslav||Rytíři Kladno|HC Verva Litvínov|
48|21.02.2027 16:00|Energie Karlovy Vary|Bílí Tygři Liberec||HC Sparta Praha|HC Kometa Brno|
49|26.02.2027 18:00|Bílí Tygři Liberec|Motor České Budějovice||HC Olomouc|Mountfield HK|
50|28.02.2027 17:00|HC Dynamo Pardubice|Bílí Tygři Liberec||Motor České Budějovice|HC Vítkovice Ridera|
51|02.03.2027 17:30|HC Kometa Brno|Bílí Tygři Liberec||HC Verva Litvínov|Energie Karlovy Vary|
52|05.03.2027 17:30|HC Sparta Praha|Bílí Tygři Liberec||Motor České Budějovice|HC Oceláři Třinec|
"""

    // Nejdřív obránci, od DEFENDERS dál útočníci
    val skaters = listOf(
        "2 Layton Ahac", "79 Tomáš Galvas", "67 Tomáš Hanousek", "29 Michal Ivan",
        "19 Lukáš Kachlíř", "21 Vojtěch Pilíšek", "44 Radim Šimek", "90 Denis Zeman",
        "8 Kristaps Zile", "77 Martin Faško-Rudáš", "41 Tomáš Filippi", "94 Jakub Hujer",
        "81 Filip Jansa", "25 Radan Lenc", "14 Adam Musil", "71 Adam Najman",
        "13 Jaromír Pérez", "83 Servác Petrovský", "82 Ondřej Procházka", "20 Jaromír Pytlík",
        "18 Jakub Rychlovský", "43 Filip Sandberg", "27 Vasyl Špilka", "53 Jaroslav Vlach"
    )
    const val DEFENDERS = 9

    fun rounds(): List<Round> = ROUNDS.trim().lines().map { line ->
        val parts = line.split("|")
        val start = Ui.parseDate(parts[1])!! // data jsou napsaná v kódu, takže tvar je jistý
        Round(
            id = "",
            number = parts[0].toInt(),
            start = start,
            deadline = Round.defaultDeadline(start),
            mainMatch = match(parts[2], parts[3], parts[4]),
            secondMatch = match(parts[5], parts[6], parts[7]),
            question = "",
            questionPoints = 0,
            goals = emptyMap(),
            assists = emptyMap(),
            evaluated = false
        )
    }

    private fun match(home: String, away: String, score: String): Match {
        // Prázdný text se na číslo nepřevede a vyjde null, tedy zápas bez výsledku
        val goals = score.split(":").map { it.toIntOrNull() }
        return Match(home, away, goals[0], goals.getOrNull(1))
    }
}
