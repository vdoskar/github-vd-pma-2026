# 16AdventOfSII: Advent of SII (vánoční aplikace)

**Zadání:** [Úkol 014, Vánoční aplikace](https://github.com/zizanek/github-tz-pma-2026/issues/14)  
**Wiki:** [008c DataStore](https://github.com/zizanek/github-tz-pma-2026/wiki/008c-%E2%80%90-Ukl%C3%A1d%C3%A1n%C3%AD-dat-%28Data-Store%29), [009a Room](https://github.com/zizanek/github-tz-pma-2026/wiki/009a-%E2%80%90-Room), [013b Navigace](https://github.com/zizanek/github-tz-pma-2026/wiki/013b-%E2%80%90--Navigace-%E2%80%90-uk%C3%A1zka), [015 Intenty a AlertDialog](https://github.com/zizanek/github-tz-pma-2026/wiki/015-%E2%80%90-Implicitn%C3%AD-Intenty-a-AlertDialog)  

## Co aplikace dělá

Adventní kalendář inspirovaný webem [Advent of Code](https://adventofcode.com/), ale pro studenty navazujícího oboru Systémové inženýrství a informatika na EF TUL. Na každý den od 1. do 24. prosince je jedna úloha z předmětů, které mají v prvním semestru.

- V kalendáři se dny odemykají podle data. Zamčený den jen oznámí, kdy se otevře.
- U výzvy uživatel napíše číslo a aplikace ho ověří. Po vyřešení ukáže vysvětlení.
- Za výzvu bez nápovědy je zlatá hvězda, s nápovědou stříbrná.
- Úloha na 24. prosince používá odpovědi z předchozích dnů.
- Přehled ukazuje počet hvězd a postup podle předmětů, výsledek jde sdílet.
- V Nastavení jde postup smazat.
- Všechno se ukládá jen v telefonu, internet není potřeba.

| Kalendář | Výzva | Vyřešeno | Přehled |
|---|---|---|---|
| <img src="docs/screenshots/calendar.png" width="190"> | <img src="docs/screenshots/challenge.png" width="190"> | <img src="docs/screenshots/solved.png" width="190"> | <img src="docs/screenshots/stats.png" width="190"> |

## Jak aplikaci předvést

Advent už skončil, takže podle skutečného data je odemčených všech 24 dnů.

1. V kalendáři zapnout **Testovací přepínač dne**.
2. Táhnout posuvníkem. Dny se zamykají a odemykají už při tažení. Úplně vlevo je 30. listopadu (vše zamčené), vpravo Štědrý den.
3. Klepnout na zamčený den, zobrazí se zpráva, kdy se otevře.
4. Otevřít odemčený den, zadat špatnou odpověď, pak klepnout na **Zobrazit odpověď** a zadat správnou.
5. Ukázat Přehled a v Nastavení smazání postupu.

Tlačítko Zobrazit odpověď je vidět jen při zapnutém testovacím přepínači a nahrazuje nápovědu. Nápovědu a stříbrnou hvězdu jde ukázat s vypnutým přepínačem.

Přepnutí dne hvězdy nemaže, mění jen to, co je zamčené.

## Co jsme použili a kde se to bralo

Aplikace používá jen postupy, které už byly v předchozích úkolech.

| Co | Předchozí úkol | K čemu je tady |
|---|---|---|
| Navigation Component, Toolbar, spodní lišta | [`13NavigationDemo`](../13NavigationDemo) | přepínání Kalendář, Přehled, Nastavení |
| Fragmenty | [`07fragmenty`](../07fragmenty), [`08bDataStore`](../08bDataStore) | tři hlavní obrazovky |
| Room, Flow | [`09NoteApp`](../09NoteApp) | uložený postup |
| RecyclerView, ListAdapter | [`09NoteApp`](../09NoteApp) | seznam 24 dnů |
| MutableStateFlow, collectLatest | [`09NoteApp`](../09NoteApp) (hledání) | počet odemčených dnů |
| Druhá aktivita a `putExtra` | [`09NoteApp`](../09NoteApp) (úprava poznámky) | otevření výzvy s číslem dne |
| Preferences DataStore, SwitchMaterial, Snackbar | [`08bDataStore`](../08bDataStore) | testovací den a krátké zprávy |
| SeekBar | [`04objednavka`](../04objednavka) | posuvník dne |
| Data class s `@StringRes` | [`12bMustangRoulette`](../12bMustangRoulette) | seznam výzev |
| `toIntOrNull` | [`12aRandomApp`](../12aRandomApp) | kontrola odpovědi |
| AlertDialog, sdílení přes Intent | [`14IntentsDialog`](../14IntentsDialog) | nápověda, smazání, sdílení |
| Vlastní tmavé barvy v `themes.xml` | [`08bDataStore`](../08bDataStore) | vzhled aplikace |

## Struktura kódu

```
MainActivity.kt             horní lišta a spodní navigace
ChallengeActivity.kt        obrazovka jedné výzvy
data/
  Challenge.kt              jedna výzva (data class)
  Challenges.kt             seznam 24 výzev a správné odpovědi
  Progress.kt               tabulka s postupem (Entity)
  ProgressDao.kt            dotazy do databáze
  AdventDatabase.kt         databáze Room
  AdventDatabaseInstance.kt jediná instance databáze
ui/
  CalendarFragment.kt       seznam dnů a testovací přepínač
  DayAdapter.kt             jeden řádek seznamu
  StatsFragment.kt          přehled a sdílení
  SettingsFragment.kt       o aplikaci a smazání postupu
res/values/challenges.xml   texty výzev
```

## Jak to funguje

### Odemykání dnů

`System.currentTimeMillis()` vrátí aktuální čas v milisekundách. V kódu je uložený začátek 1. prosince 2026 ve stejných jednotkách. Rozdíl vydělený délkou dne říká, kolik dnů uběhlo:

```kotlin
if (now < ADVENT_START) return 0
val day = (now - ADVENT_START) / DAY_MILLIS + 1
return if (day > Challenges.all.size) Challenges.all.size else day.toInt()
```

Při zapnutém testovacím přepínači se místo toho použije hodnota posuvníku.

### Překreslení kalendáře

Počet odemčených dnů je v `MutableStateFlow`, podobně jako hledaný text v `09NoteApp`. Když se změní, `collectLatest` spustí svůj blok znovu. Uvnitř se sbírá postup z databáze, takže se seznam překreslí i po vyřešení výzvy:

```kotlin
unlockedDays.collectLatest { unlocked ->
    progressDao.getAllProgress().collect { progressList ->
        adapter.submitList(createItems(unlocked, progressList))
    }
}
```

### Otevření výzvy

Kalendář pošle číslo dne v Intentu a `ChallengeActivity` si ho přečte. Stejně se v `09NoteApp` posílá ID poznámky do úpravy.

```kotlin
Intent(requireContext(), ChallengeActivity::class.java)
    .putExtra(ChallengeActivity.EXTRA_DAY, item.challenge.day)
```

### Uložení postupu

Při prvním otevření výzvy se do tabulky vloží řádek. Po použití nápovědy nebo správné odpovědi se jen upraví. `copy` vytvoří kopii záznamu a změní v ní jednu hodnotu:

```kotlin
progress = progress.copy(solved = true)
progressDao.update(progress)
```

## Proč Room i DataStore

V DataStore jsou dvě jednoduché hodnoty, zapnutý testovací režim a testovací den. V Room je postup, což je tabulka až o 24 řádcích. Texty výzev se nemění, proto jsou v resources a ne v databázi.

## Otázky ke zkoušce

**Co se stane při otočení displeje?**  
Obrazovka se vytvoří znovu a načte si stav z databáze a z DataStore. Rozepsanou odpověď si `EditText` obnoví sám, protože má `id`.

**Proč se `_binding` v `onDestroyView` nastavuje na null?**  
Fragment může existovat déle než jeho view. Bez toho by staré view zbytečně zůstalo v paměti.

**Proč `viewLifecycleOwner.lifecycleScope`?**  
Korutina se zruší zároveň s view, takže nesahá na prvky, které už neexistují.

**Proč jsou funkce v DAO `suspend`?**  
Práce s databází může chvíli trvat a na hlavním vlákně by zasekla aplikaci.

**K čemu je `repeatOnLifecycle(STARTED)`?**  
Data se sbírají jen tehdy, když je obrazovka vidět.

**Jde kalendář obejít změnou data v telefonu?**  
Ano. Bez serveru tomu zabránit nejde.

## Předměty a řešení

Předměty jsou podle [studijního průvodce EF TUL 2026/27](https://www.ef.tul.cz/AKA/1335/informace-o-studiu-2026-2027-1.pdf) (kap. 4.2, 1. semestr) a témata podle sylabů ve STAGu. Sylabus CADu se nepodařilo načíst, jeho tři úlohy jsou z obecných základů. Vynechané jsou Základy strojírenské výroby.

<details>
<summary>Řešení všech výzev</summary>

| Den | Předmět | Téma | Odpověď |
|---|---|---|---|
| 1 | Programování mobilních aplikací | životní cyklus aktivity | 243516 |
| 2 | Marketingový výzkum | průměr, medián, modus | 24 |
| 3 | Projektové řízení | kritická cesta | 14 |
| 4 | CAD | měřítko a kóta | 180 |
| 5 | Informační management | dostupnost podle SLA | 216 |
| 6 | Angličtina | slovní zásoba (Feedback) | 2541 |
| 7 | Management inovací | druhy inovací | 3214 |
| 8 | Unix a Internet | přístupová práva | 750 |
| 9 | Programování mobilních aplikací | kolekce v Kotlinu | 90 |
| 10 | Marketingový výzkum | velikost vzorku | 385 |
| 11 | Projektové řízení | časová rezerva | 3 |
| 12 | CAD | objem a hmotnost | 180 |
| 13 | Informační management | MTBF | 178 |
| 14 | Počítačová typografie | sazba do sloupců | 77 |
| 15 | Programování mobilních aplikací | SQL dotaz v Room | 11 |
| 16 | Marketingový výzkum | chí-kvadrát | 4 |
| 17 | Projektové řízení | odhad nákladů (EAC) | 500 |
| 18 | Management inovací | čistá současná hodnota | 20 |
| 19 | CAD | stupně volnosti | 11 |
| 20 | Angličtina | prodejní techniky | 2134 |
| 21 | Informační management | server, nebo cloud (TCO) | 6 |
| 22 | Marketingový výzkum | lineární regrese | 9 |
| 23 | Strategic Management | BCG matice | 1324 |
| 24 | Finále | 24 × 90 + 216 + 9 × 4 | 2412 |

</details>

## Testování

Vyzkoušeno v emulátoru Pixel 8 (API 37):

- vyřešení všech 24 výzev a závěrečný dialog
- prázdná a špatná odpověď, nápověda a stříbrná hvězda
- posuvník dne, zamčený den, zachování nastavení po zavření aplikace
- otočení displeje
- sdílení výsledku a smazání postupu

## Poznámky

- Téma určuje zadání, proto tu není Mustang.
- Aplikace je vždy tmavá, světlý režim nemá.
- Začátek adventu 2026 je napevno v `CalendarFragment.kt` (`ADVENT_START`). Pro další rok se musí změnit.
- Aplikace je školní projekt a není spojená s TUL ani s Advent of Code.
