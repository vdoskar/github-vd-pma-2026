# 00-test – Uhodni číslo (1–100)

**Zadání:** [Úkol 002 – Instalace Android Studia, příprava prostředí, vyzkoušení první připravené aplikace](https://github.com/zizanek/github-tz-pma-2026/issues/2)  
**Wiki:** [001 – Příprava prostředí](https://github.com/zizanek/github-tz-pma-2026/wiki/001-%E2%80%90-P%C5%99%C3%ADprava-prost%C5%99ed%C3%AD)  

## Co aplikace dělá

Minihra: aplikace si „myslí“ náhodné číslo 1–100, uživatel tipuje a dostává nápovědu *větší / menší*. Počítá pokusy, po uhodnutí nabídne novou hru.

## Co je nového (první aplikace)

- Založení projektu ze šablony **Empty Views Activity** (XML layout + Kotlin).
- Spuštění v emulátoru (AVD) – ověření, že prostředí funguje.
- **ConstraintLayout** s vertikálním řetězcem (`layout_constraintVertical_chainStyle="packed"`) – prvky vycentrované pod sebou.
- Propojení XML a Kotlinu přes **`findViewById`**.
- **Edge-to-edge**: `enableEdgeToEdge()` + `setOnApplyWindowInsetsListener`, aby obsah nebyl pod status barem / navigační lištou.

## Jak to funguje

- `MainActivity.kt`
  - `secretNumber = Random.nextInt(1, 101)` – horní mez je *exkluzivní*, proto 101.
  - Stav hry drží tři proměnné: `secretNumber`, `attempts`, `gameOver`.
  - Klik na tlačítko:
    1. pokud je hra u konce → reset a `return@setOnClickListener`,
    2. skryje klávesnici (`InputMethodManager.hideSoftInputFromWindow`),
    3. `toIntOrNull()` – bezpečný převod textu na číslo (neplatný vstup = `null`, žádný pád),
    4. `when` porovná tip s tajným číslem a nastaví text + barvu výsledku.
- `activity_main.xml` – `EditText` s `inputType="number"` a `maxLength="3"` (klávesnice jen s čísly).

## Co jsem se naučil

- Rozdíl IDE / SDK / AVD / Gradle a jak spustit appku v emulátoru.
- Základní stavbu aktivity (`onCreate`, `setContentView`).
- Ošetření uživatelského vstupu (`toIntOrNull`, rozsah `in 1..100`).
- `return@label` – předčasný návrat z lambdy.

## Poznámky

- Jde o ukázkovou aplikaci z wiki, proto jsou texty zatím **natvrdo v kódu/XML** (správně by měly být ve `strings.xml` – to se řeší od další aplikace).
- V `MainActivity.kt` je `package com.example.myapp001`, zatímco složka je `a00_test` (zkopírovaný kód z wiki) – funguje to, ale balíček nesedí se strukturou složek.
