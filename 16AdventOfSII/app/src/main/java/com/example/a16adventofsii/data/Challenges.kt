package com.example.a16adventofsii.data

import com.example.a16adventofsii.R

/**
 * Seznam všech 24 výzev, seřazený podle dne. Index v seznamu je tedy den - 1.
 * Texty jsou v res/values/challenges.xml, tady jsou odkazy na ně a správné odpovědi.
 */
object Challenges {
    val all = listOf(
        Challenge(
            1, R.string.subject_pma, R.string.day_01_title,
            R.string.day_01_story, R.string.day_01_task,
            R.string.day_01_hint, R.string.day_01_explanation, 243516
        ),
        Challenge(
            2, R.string.subject_mva, R.string.day_02_title,
            R.string.day_02_story, R.string.day_02_task,
            R.string.day_02_hint, R.string.day_02_explanation, 24
        ),
        Challenge(
            3, R.string.subject_pr, R.string.day_03_title,
            R.string.day_03_story, R.string.day_03_task,
            R.string.day_03_hint, R.string.day_03_explanation, 14
        ),
        Challenge(
            4, R.string.subject_cad, R.string.day_04_title,
            R.string.day_04_story, R.string.day_04_task,
            R.string.day_04_hint, R.string.day_04_explanation, 180
        ),
        Challenge(
            5, R.string.subject_im, R.string.day_05_title,
            R.string.day_05_story, R.string.day_05_task,
            R.string.day_05_hint, R.string.day_05_explanation, 216
        ),
        Challenge(
            6, R.string.subject_aj, R.string.day_06_title,
            R.string.day_06_story, R.string.day_06_task,
            R.string.day_06_hint, R.string.day_06_explanation, 2541
        ),
        Challenge(
            7, R.string.subject_mi, R.string.day_07_title,
            R.string.day_07_story, R.string.day_07_task,
            R.string.day_07_hint, R.string.day_07_explanation, 3214
        ),
        Challenge(
            8, R.string.subject_uxi, R.string.day_08_title,
            R.string.day_08_story, R.string.day_08_task,
            R.string.day_08_hint, R.string.day_08_explanation, 750
        ),
        Challenge(
            9, R.string.subject_pma, R.string.day_09_title,
            R.string.day_09_story, R.string.day_09_task,
            R.string.day_09_hint, R.string.day_09_explanation, 90
        ),
        Challenge(
            10, R.string.subject_mva, R.string.day_10_title,
            R.string.day_10_story, R.string.day_10_task,
            R.string.day_10_hint, R.string.day_10_explanation, 385
        ),
        Challenge(
            11, R.string.subject_pr, R.string.day_11_title,
            R.string.day_11_story, R.string.day_11_task,
            R.string.day_11_hint, R.string.day_11_explanation, 3
        ),
        Challenge(
            12, R.string.subject_cad, R.string.day_12_title,
            R.string.day_12_story, R.string.day_12_task,
            R.string.day_12_hint, R.string.day_12_explanation, 180
        ),
        Challenge(
            13, R.string.subject_im, R.string.day_13_title,
            R.string.day_13_story, R.string.day_13_task,
            R.string.day_13_hint, R.string.day_13_explanation, 178
        ),
        Challenge(
            14, R.string.subject_pt, R.string.day_14_title,
            R.string.day_14_story, R.string.day_14_task,
            R.string.day_14_hint, R.string.day_14_explanation, 77
        ),
        Challenge(
            15, R.string.subject_pma, R.string.day_15_title,
            R.string.day_15_story, R.string.day_15_task,
            R.string.day_15_hint, R.string.day_15_explanation, 11
        ),
        Challenge(
            16, R.string.subject_mva, R.string.day_16_title,
            R.string.day_16_story, R.string.day_16_task,
            R.string.day_16_hint, R.string.day_16_explanation, 4
        ),
        Challenge(
            17, R.string.subject_pr, R.string.day_17_title,
            R.string.day_17_story, R.string.day_17_task,
            R.string.day_17_hint, R.string.day_17_explanation, 500
        ),
        Challenge(
            18, R.string.subject_mi, R.string.day_18_title,
            R.string.day_18_story, R.string.day_18_task,
            R.string.day_18_hint, R.string.day_18_explanation, 20
        ),
        Challenge(
            19, R.string.subject_cad, R.string.day_19_title,
            R.string.day_19_story, R.string.day_19_task,
            R.string.day_19_hint, R.string.day_19_explanation, 11
        ),
        Challenge(
            20, R.string.subject_aj, R.string.day_20_title,
            R.string.day_20_story, R.string.day_20_task,
            R.string.day_20_hint, R.string.day_20_explanation, 2134
        ),
        Challenge(
            21, R.string.subject_im, R.string.day_21_title,
            R.string.day_21_story, R.string.day_21_task,
            R.string.day_21_hint, R.string.day_21_explanation, 6
        ),
        Challenge(
            22, R.string.subject_mva, R.string.day_22_title,
            R.string.day_22_story, R.string.day_22_task,
            R.string.day_22_hint, R.string.day_22_explanation, 9
        ),
        Challenge(
            23, R.string.subject_sm, R.string.day_23_title,
            R.string.day_23_story, R.string.day_23_task,
            R.string.day_23_hint, R.string.day_23_explanation, 1324
        ),
        Challenge(
            24, R.string.subject_all, R.string.day_24_title,
            R.string.day_24_story, R.string.day_24_task,
            R.string.day_24_hint, R.string.day_24_explanation, 2412
        )
    )
}
