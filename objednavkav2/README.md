# objednavkav2 – Rezervace Mustanga (v2, více aktivit)

**Zadání:** [Úkol 005 – Aplikace pro objednávku V2](https://github.com/zizanek/github-tz-pma-2026/issues/5)  
**Wiki:** [005 – Objednávka v2 – více aktivit, constraint layout, scrollview](https://github.com/zizanek/github-tz-pma-2026/wiki/005-%E2%80%90-Objedn%C3%A1vka-v2-%E2%80%90-v%C3%ADce-aktivit,-constraint-layout,-scrollview)  
**Předchozí verze:** [`04objednavka`](../04objednavka)  

## Co aplikace dělá

1. **MainActivity** – výběr Mustanga (RadioButtony vedle sebe), doplňky, živá cena za hodinu.
2. Tlačítko **Zarezervovat** otevře **SummaryActivity** – rekapitulace (model, doplňky, cena) + informace k rezervaci.
3. Tlačítko **Zpět k úpravě** zavře rekapitulaci a vrátí se k formuláři (výběr zůstane zachovaný).

## Co je nového oproti `04objednavka`

- **Druhá aktivita** (`SummaryActivity`) – zaregistrovaná v `AndroidManifest.xml` (`android:exported="false"`, jde otevřít jen z této appky).
- **Explicitní Intent** + **extras** pro předání dat mezi obrazovkami.
- **ConstraintLayout** uvnitř ScrollView – prvky se pozicují vazbami (`layout_constraintTop_toBottomOf`…), šířka `0dp` = „roztáhni mezi vazby“.
- RadioGroup vodorovně s `layout_weight="1"` – tři stejně široká tlačítka.
- `finish()` pro návrat zpět.
- `buildList { }` a `joinToString` pro sestavení seznamu doplňků.

## Jak to funguje

**Odeslání dat (MainActivity):**
```kotlin
val summaryIntent = Intent(this, SummaryActivity::class.java).apply {
    putExtra(EXTRA_MUSTANG_NAME, selectedMustangName())
    putExtra(EXTRA_TOTAL_PRICE, totalPrice())
    putExtra(EXTRA_PHOTOGRAPHY, binding.cbPhotography.isChecked)
    putExtra(EXTRA_DRIFT_WHEELS, binding.cbDriftWheels.isChecked)
}
startActivity(summaryIntent)
```
- Klíče jsou konstanty v `companion object` → žádné překlepy, obě aktivity používají stejný název.

**Přijetí dat (SummaryActivity):**
- `intent.getStringExtra(...) ?: getString(R.string.unknown_mustang)` – výchozí hodnota, kdyby extra chyběla.
- `getBooleanExtra(key, false)`, `getIntExtra(key, 0)` – u primitivních typů se výchozí hodnota zadává přímo.

## Co jsem se naučil

- Více obrazovek = více aktivit, každá musí být v manifestu.
- Předávání dat přes `Intent` extras a návrat přes `finish()` (aktivita se odebere ze zásobníku – back stack).
- Práci s ConstraintLayoutem a kombinaci se ScrollView.

## Poznámky

- Cena je zde za 1 hodinu (bez SeekBaru z v1), doplňky se účtují jednou za rezervaci.
- Texty jen česky (`values/`), bez překladů.
- ID `tvSelectedBike` je pozůstatek z učitelova vzoru s koly.
