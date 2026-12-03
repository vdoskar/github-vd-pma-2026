# 01hodkostkou – Hod kostkou (XML verze)

**Zadání:** [Úkol 003 – Hod kostkou – XML a Jetpack Compose](https://github.com/zizanek/github-tz-pma-2026/issues/3)  
**Wiki:** [003 – Hod kostkou](https://github.com/zizanek/github-tz-pma-2026/wiki/003-%E2%80%90-Hod-kostkou)  
**Dvojče:** [`01composehodkostkou`](../01composehodkostkou) – stejná appka v Jetpack Compose.  

## Co aplikace dělá

Po stisku tlačítka **Hodit** se kostka chvíli „protáčí“ (animace náhodných stěn) a pak zobrazí výsledek 1–6.

## Co je nového oproti `00-test`

- **LinearLayout** (svislý, `gravity="center"`) místo ConstraintLayoutu – pro jednoduchou obrazovku stačí.
- Kostka se kreslí **Unicode znaky** `⚀ ⚁ ⚂ ⚃ ⚄ ⚅` v `TextView` (velké `textSize`), není potřeba žádný obrázek.
- **Korutiny**: `lifecycleScope.launch { ... delay(250) ... }` – jednoduchá animace bez blokování UI.

## Jak to funguje

```kotlin
rollButton.setOnClickListener {
    lifecycleScope.launch {
        rollButton.isEnabled = false      // zabrání opakovanému kliknutí během animace
        repeat(10) {                      // 10× ukáže náhodnou stěnu
            diceView.text = diceSymbols.random()
            delay(250)                    // pauza 250 ms – NEblokuje hlavní vlákno
        }
        val diceValue = (1..6).random()   // skutečný výsledek
        diceView.text = diceSymbols[diceValue - 1]
        rollButton.isEnabled = true
    }
}
```

- `lifecycleScope` – korutina je svázaná s životním cyklem aktivity, při zavření aktivity se sama zruší.
- `delay()` vs. `Thread.sleep()` – `delay` jen uspí korutinu, UI dál reaguje.

## Co jsem se naučil

- LinearLayout a zarovnání (`gravity`, `orientation`).
- První použití korutin a `lifecycleScope` pro časované akce.
- Vypnutí tlačítka (`isEnabled`) jako ochranu proti vícenásobnému spuštění.

## Poznámky

- Texty jsou stále natvrdo v XML (`"Hoď kostkou"`, `"Hodit"`) a používá se `findViewById` – View Binding přichází až v `04objednavka`.
