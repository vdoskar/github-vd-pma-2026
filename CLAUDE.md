# CLAUDE.md

Školní repozitář s úkoly na předmět **PMA** (programování mobilních aplikací, Android), ak. rok 2026/27.

- Wiki učitele (návody + konvence): https://github.com/zizanek/github-tz-pma-2026/wiki
  - lokálně čitelné přes `git clone https://github.com/zizanek/github-tz-pma-2026.wiki.git` (na Windows checkout selže kvůli `:` v názvu souboru → číst přes `git show HEAD:<soubor>`)
- Zadání úkolů: https://github.com/zizanek/github-tz-pma-2026/issues
  - číst přes `gh issue view <N> -R zizanek/github-tz-pma-2026` (na Windows může být potřeba `export PATH="$PATH:/c/Program Files/GitHub CLI"`)
  - před prací na úkolu vždy přečíst celé issue **i wiki stránky, na které odkazuje**
  - issue často obsahuje sekci „Kód ke zkopírování“ → použít ten kód tak, jak je, nepřepisovat ho po svém
  - checkboxy v issue = checklist požadavků; na konci ověřit, že je splněný každý bod

## Hlavní pravidla

1. **Dodržet zadání.** Udělat přesně to, co chce issue / wiki stránka. Nic navíc, žádné „vylepšení“, které zadání nežádá.
2. **Držet se konvencí učitele z wiki.** Pokud wiki ukazuje konkrétní postup (API, strukturu, pojmenování), použít ho, i když existuje „modernější“ nebo elegantnější varianta. Žádné vlastní architektury, extra knihovny, DI frameworky, MVVM apod., pokud je zadání nechce.
3. **Téma Mustang.** Učitel chce u volných zadání vlastní téma (sám má kola). Kde zadání dává volnost v obsahu aplikace (data, texty, obrázky), zaměřit ji na Ford Mustang (viz `04objednavka` – půjčovna Mustangů). Pokud zadání téma určuje (např. poznámky, vánoční app), držet se zadání – Mustang tam jen pokud dává smysl a nejde proti zadání.
4. **Dobře dokumentovat kód.** Učitel požaduje, aby student výslednému kódu rozuměl (i u zkoušky) – komentáře česky, vysvětlit *co a proč* dělá daný blok. KDoc u tříd a netriviálních funkcí, krátké komentáře u důležitých kroků (DB operace, korutiny, navigace, binding). Ne komentovat každý triviální řádek.
5. Pokud je zadání nejasné nebo si odporuje s wiki, **zeptat se**, ne si vymýšlet.

## Struktura repozitáře

Každý úkol = samostatný Android Studio projekt ve vlastní složce s prefixem čísla lekce:
`00-test`, `01hodkostkou`, `01composehodkostkou`, `04objednavka`, `objednavkav2`, `07fragmenty`, `08aSharedPref`, `08bDataStore`, `09NoteApp`, `10FirestoreTest`.

Nový úkol → nová složka `NN<Nazev>`, kde `NN` je **pořadové číslo podle toho, jak uživatel úkoly dělá – NE číslo issue** (např. `01hodkostkou` je issue #3). Číslo = poslední použité + 1; pokud není jasné, zeptat se. Doporučené jméno projektu z issue (např. `MyApp014aChristmasApp`) nepřebírat, držet se tohoto stylu. Neupravovat starší úkoly, pokud to zadání nevyžaduje (navazující úkol = typicky nová složka, viz `objednavkav2`).

## Nastavení nových projektů (společné pro všechny úkoly)

Nový projekt zakládat v Android Studiu: **New Project → Phone and large screens → Empty Views Activity**, jazyk **Kotlin**, build configuration language **Kotlin DSL (`build.gradle.kts`)**.

| Nastavení | Hodnota | Kde |
|---|---|---|
| **Minimum SDK** | **API 34 (Android 14)** → `minSdk = 34` | průvodce novým projektem / `app/build.gradle.kts` |
| compileSdk | `release(37)` (výchozí ze šablony) | `app/build.gradle.kts` |
| targetSdk | `37` (výchozí ze šablony) | `app/build.gradle.kts` |
| Java | `JavaVersion.VERSION_11` (source i target) | `compileOptions` v `app/build.gradle.kts` |
| AGP / Gradle | AGP `9.4.1`, Gradle `9.6.0` | `gradle/libs.versions.toml`, `gradle-wrapper.properties` |
| Package | `com.example.<nazevprojektu>` (výchozí) | průvodce |

- Hodnoty ze šablony neměnit (žádné upgrady/downgrady verzí), jen nastavit `minSdk = 34`.
- Po založení hned zapnout View Binding: `buildFeatures { viewBinding = true }`.
- Výjimka: `08aSharedPref` a `08bDataStore` mají `minSdk = 24` – u nových projektů to nekopírovat, vždy 34.

**Emulátor (lokální AVD):** `Pixel_8` – profil **Pixel 8**, x86_64. Systémový obraz je **Android API 37, Google Play** (`google_apis_playstore`). Wiki doporučuje API 34/35 a obraz *Google APIs*, ale tenhle emulátor funguje i tak (API 37 ≥ minSdk 34), proto ho kvůli tomu neměnit.

## Technické konvence (z wiki)

- **Jazyk:** Kotlin. **UI:** XML layouty + šablona *Empty Views Activity* (Compose jen když to zadání výslovně chce).
- **View Binding** místo `findViewById` (`buildFeatures { viewBinding = true }`, `private lateinit var binding: ActivityXBinding`).
- **Žádné hardcoded stringy** – všechny texty pro uživatele do `res/values/strings.xml`, klíče `snake_case` bez diakritiky. Dynamické texty přes parametry (`%1$s`, `getString(R.string.x, arg)`).
- **Lokalizace:** výchozí jazyk v `res/values/` (čeština je ve výuce OK), překlady do `values-xx/` jen pokud to zadání chce.
- **Drawable:** `snake_case`, jen `a-z0-9_`, prefixy `ic_` (ikony), `bg_` (pozadí), `btn_` (stavy tlačítek).
- **Layouty:** ConstraintLayout pro složitější obrazovky, LinearLayout pro jednoduché, ScrollView pro přetékající obsah.
- **ID view prvků:** camelCase s prefixem typu, jak je v repu zavedeno (`btnSaveNote`, `tvOrderSummary`, `ivMustang`, `rgMustangs`, `rbMustangV8`, `editTextTitle`).
- **Room / DataStore / SharedPreferences / Firestore:** postupovat přesně podle odpovídajícího tutoriálu na wiki (009x, 008x, 010x), včetně názvů tříd a struktury balíčků (`data/`).
- `google-services.json` se necommituje (je v `.gitignore`).
- Verze SDK/knihoven nechávat podle šablony Android Studia, neupgradovat bez důvodu.

## Git

- **Nikdy necommitovat ani nepushovat automaticky.** Commit / push jen když o to uživatel v dané chvíli výslovně požádá; souhlas neplatí pro další commity. Commit message krátce česky, co se v úkolu udělalo.
- Necommitovat `build/`, `.gradle/`, `.idea/`, `local.properties`, `*.apk`.
