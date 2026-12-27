package com.example.a16adventofsii.data

import androidx.annotation.StringRes

/**
 * Jedna denní výzva. Drží jen odkazy na texty ve strings (jako Mustang v 12bMustangRoulette).
 * Odpověď je vždy celé číslo, aby se dala snadno porovnat.
 */
data class Challenge(
    val day: Int,
    @StringRes val subjectRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val storyRes: Int,
    @StringRes val taskRes: Int,
    @StringRes val hintRes: Int,
    @StringRes val explanationRes: Int,
    val answer: Int
)
