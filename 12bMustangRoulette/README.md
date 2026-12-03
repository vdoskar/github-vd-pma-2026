# 12bMustangRoulette – Mustang ruleta

**Zadání:** [Úkol 012 – Různé aplikace](https://github.com/zizanek/github-tz-pma-2026/issues/12) (druhá část: *samostatně vymyslete další aplikaci, která bude využívat prvek náhodnosti*)  
**Wiki:** [012 – Aplikace s náhodným číslem](https://github.com/zizanek/github-tz-pma-2026/wiki/012-%E2%80%90-Aplikace-s-n%C3%A1hodn%C3%BDm-%C4%8D%C3%ADslem)  
**První část úkolu:** [`12aRandomApp`](../12aRandomApp)  

## Co aplikace dělá

Po stisku **Roztočit** se obrázky Mustangů chvíli střídají (protáčení rulety) a pak aplikace náhodně vylosuje:
- **model** (2.3L Ecoboost / 5.0L V8 / Shelby GT500) – zobrazí jeho fotku,
- **barvu** (Race Red, Grabber Blue, …),
- **čas kola na okruhu** – rozsah závisí na modelu (Shelby jezdí rychleji než Ecoboost).

Výsledek přežije otočení displeje.

## Co je nového / co kombinuje z předchozích appek

- **Náhodnost na více úrovních:** `Random.nextInt(size)` pro výběr z listu/pole, `Random.nextInt(min, max + 1)` pro rozsah, `list.random()` pro animaci.
- **`data class` s anotacemi `@StringRes` / `@DrawableRes`** – model drží odkazy na text a obrázek, ne samotné hodnoty (texty zůstávají ve `strings.xml` a jdou přeložit).
- **`string-array`** v `strings.xml` pro seznam barev (`resources.getStringArray(...)`).
- **Animace přes korutinu** (`lifecycleScope.launch` + `delay`) – stejný princip jako v [`01hodkostkou`](../01hodkostkou).
- **Formátovaný řetězec se 4 parametry** a `%4$02d` (sekundy vždy dvoumístně, např. `1:05`).
- Fotky Mustangů převzaté z [`04objednavka`](../04objednavka), pojmenované podle konvence `snake_case` (`mustang_v8.png`…).

## Jak to funguje

```kotlin
private data class Mustang(
    @StringRes val nameRes: Int, @DrawableRes val imageRes: Int,
    val minLapSeconds: Int, val maxLapSeconds: Int
)
```

- `spin()`:
  1. vypne tlačítko (žádné vícenásobné spuštění),
  2. `repeat(10)` × náhodný obrázek + `delay(120)` (UI nezamrzne),
  3. vylosuje indexy `mustangIndex`, `colorIndex` a čas `lapSeconds`,
  4. `showResult()` a tlačítko zase zapne.
- `showResult()` převede sekundy na `minuty:sekundy` (`lapSeconds / 60`, `lapSeconds % 60`).
- Ukládají se jen **indexy a čas** (`onSaveInstanceState`) – z nich se výsledek po otočení displeje znovu sestaví.

## Co jsem se naučil

- Různé způsoby generování náhodných hodnot v Kotlinu a pozor na horní mez `nextInt`.
- Uchovávat v datech odkazy na resources (`@StringRes`, `@DrawableRes`) místo natvrdo psaných textů.
- Používat `string-array`.

## Poznámky

- Časy kol jsou vymyšlené, jen pro hru.
