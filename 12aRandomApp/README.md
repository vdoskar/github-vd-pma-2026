# 12aRandomApp – Uhádni číslo (1–10)

**Zadání:** [Úkol 012 – Různé aplikace](https://github.com/zizanek/github-tz-pma-2026/issues/12) (první část)  
**Wiki:** [012 – Aplikace s náhodným číslem](https://github.com/zizanek/github-tz-pma-2026/wiki/012-%E2%80%90-Aplikace-s-n%C3%A1hodn%C3%BDm-%C4%8D%C3%ADslem)  
**Druhá část úkolu:** [`12bMustangRoulette`](../12bMustangRoulette) – vlastní aplikace s prvkem náhodnosti.  

## Co aplikace dělá

- Aplikace vygeneruje tajné číslo **1–10**.
- Uživatel zadá tip a klikne na **Zkontrolovat tip**.
- Výsledek se ukáže v **Toastu**: *Správně* (s počtem pokusů) nebo *Vedle* s nápovědou větší / menší.
- Po uhodnutí se vygeneruje nové číslo a počítadlo pokusů se vynuluje.

## Co je nového oproti `00-test` (Uhodni číslo 1–100)

Je to stejný typ hry, ale už se znalostmi z dalších úkolů:
- **View Binding** místo `findViewById`.
- **Texty ve `strings.xml`** (včetně parametru `%1$d` pro počet pokusů) místo textů natvrdo.
- Výsledek v **Toastu** místo barevného `TextView`.
- Generování čísla vyčleněné do funkce `newNumber()`.
- Ochrana před systémovými lištami přes `android:fitsSystemWindows="true"` místo ručního `WindowInsets` listeneru.

## Jak to funguje

- `Random.nextInt(1, 11)` – dolní mez **včetně**, horní **bez ní** → čísla 1 až 10.
- Kliknutí:
  1. `toIntOrNull()` – prázdný / neplatný vstup → Toast *Musíš zadat číslo!*,
  2. `guess !in 1..10` → Toast *Zadej číslo od 1 do 10!*,
  3. `attempts++` a `when` porovná tip s tajným číslem,
  4. při výhře `newNumber()` + `attempts = 0`,
  5. `binding.etGuess.text.clear()` – vyčištění pole.
- `return@setOnClickListener` ukončí jen obsluhu kliknutí, ne celé `onCreate`.

## Co jsem se naučil

- Hranice intervalu u `Random.nextInt(from, until)`.
- Používat `Toast` pro krátkou zpětnou vazbu.
- Validace vstupu (null, rozsah) před zpracováním.

## Poznámky

- Kód je podle wiki 012, jediná změna: texty přesunuté do `strings.xml`.
- Náměty z wiki na rozšíření (neimplementováno, zadání je nechce): historie tipů v `TextView`, tlačítko *Nová hra*, volba obtížnosti přes `RadioGroup`.
