# 04objednavka – Mustang Rental (objednávka)

**Zadání:** [Úkol 004 – Aplikace objednávka](https://github.com/zizanek/github-tz-pma-2026/issues/4)  
**Wiki:** [000a – Práce s texty](https://github.com/zizanek/github-tz-pma-2026/wiki/000a-%E2%80%90-Pr%C3%A1ce-s-texty-v-Androidu), [000b – Překlady](https://github.com/zizanek/github-tz-pma-2026/wiki/000b-%E2%80%90-Lokalizace-a-p%C5%99eklady-v-Androidu), [000c – findViewById vs. View Binding](https://github.com/zizanek/github-tz-pma-2026/wiki/000c-%E2%80%90-findViewById-vs.-View-Binding), [000d – drawable](https://github.com/zizanek/github-tz-pma-2026/wiki/000d-%E2%80%90-Pravidla-a-konvence-pro-pojmenov%C3%A1n%C3%AD-soubor%C5%AF-ve-slo%C5%BEce-%60drawable%60)  

## Co aplikace dělá

Pronájem Fordu Mustang (vlastní téma místo učitelových kol):
- výběr modelu (**2.3L Ecoboost / 5.0L V8 / Shelby GT500**) přes RadioButtony → mění se fotka,
- doplňky přes CheckBoxy (focení, driftovací pneu),
- délka pronájmu 1–8 h přes SeekBar,
- cena se přepočítává živě, tlačítko **Objednat** vypíše souhrn objednávky.

## Co je nového oproti předchozím appkám

- **View Binding** (`viewBinding = true`) místo `findViewById` – `binding.rgMustangs`, `binding.ivMustang`…
- **Všechny texty ve `strings.xml`** – žádné hardcoded stringy.
- **Lokalizace do 3 jazyků:** `values/` (angličtina = výchozí), `values-cs/` (čeština), `values-de/` (němčina).
- **Formátované řetězce s parametry:** `getString(R.string.order_summary, mustang.text, hours, ...)` s `%1$s`, `%2$d`…
- Nové prvky: `RadioGroup`/`RadioButton`, `CheckBox`, `SeekBar`, `ImageView`.
- **ScrollView** obalující LinearLayout – obsah jde posouvat, když se nevejde.
- Vlastní obrázky v `res/drawable` (`eco.png`, `v8.png`, `shelby.png`).
- Přístupnost: `contentDescription` u obrázku, `accessibilityHeading`, `accessibilityLiveRegion="polite"` (čtečka ohlásí změnu ceny), `minHeight="48dp"` pro dotykové plochy.

## Jak to funguje

- Všechny listenery (RadioGroup, CheckBoxy, SeekBar) volají jednu funkci `updateOrder()` → jediné místo s logikou výpočtu.
- `updateOrder(showSummary = true)` – stejná funkce, ale po kliknutí na **Objednat** navíc vypíše souhrn (výchozí hodnota parametru).
- Výběr modelu: `when (binding.rgMustangs.checkedRadioButtonId)` → hodinová sazba a obrázek.
- Cena: `hourlyRate * hours + focení (500) + drift pneu (1000)`.
- SeekBar potřebuje `object : SeekBar.OnSeekBarChangeListener` (anonymní objekt se 3 metodami), využívá se jen `onProgressChanged`.

## Co jsem se naučil

- Zapnout a používat View Binding (`ActivityMainBinding.inflate(layoutInflater)`).
- Extrahovat texty do `strings.xml` (Alt+Enter → *Extract string resource*) a přidat jazyk přes Translations Editor.
- Jak Android vybírá jazyk (fallback na `values/`).
- Pracovat s formulářovými prvky a reagovat na jejich změny.

## Poznámky

- Výchozí jazyk je zde angličtina (`values/`), čeština je v `values-cs/` – „profesionální“ varianta z wiki 000b. Ostatní appky mají výchozí češtinu.
- Názvy obrázků `eco.png`, `v8.png`, `shelby.png` jsou validní, ale nepoužívají prefix podle wiki 000d.
- Navazuje na ni [`objednavkav2`](../objednavkav2).
