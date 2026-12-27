# 15RestApi – Generátor programátorských vtipů (REST API + JSON)

**Zadání:** [Úkol 016 – Rest API](https://github.com/zizanek/github-tz-pma-2026/issues/16)  
**Wiki:** [016a – Práce s REST API (JSON)](https://github.com/zizanek/github-tz-pma-2026/wiki/016a-%E2%80%90-Pr%C3%A1ce-s-REST-API-(JSON)), [016b – Práce s REST API (Retrofit + Gson)](https://github.com/zizanek/github-tz-pma-2026/wiki/016b-%E2%80%90-Pr%C3%A1ce-s-REST-API-(Retrofit---Gson))  

## Co aplikace dělá

- Po spuštění a po stisku **Načíst nový vtip** stáhne z internetu náhodný programátorský vtip (otázka + pointa).
- Během stahování se točí `ProgressBar` a tlačítka jsou vypnutá.
- Bez internetu nebo při chybě serveru ukáže srozumitelnou hlášku a dá se to zkusit znovu.
- **Rozšíření ze zadání:**
  1. **Sdílet** – pošle vtip do jiné aplikace (přeložený, pokud už překlad existuje).
  2. **Historie** – posledních 5 předchozích vtipů v `TextView`.
  3. **Přeložit do češtiny** – automatický překlad přes druhé REST API.
- Vtip, překlad i historie přežijí otočení displeje.

| Vtip a historie | Překlad | Načítání | Bez internetu |
|---|---|---|---|
| <img src="docs/screenshots/joke.png" width="190"> | <img src="docs/screenshots/translation.png" width="190"> | <img src="docs/screenshots/loading.png" width="190"> | <img src="docs/screenshots/error.png" width="190"> |

## Co je nového oproti předchozím appkám

- **Komunikace se serverem** – HTTP GET požadavek na veřejné REST API.
- **Oprávnění `INTERNET`** v `AndroidManifest.xml` – „normální“ oprávnění, systém ho udělí při instalaci a uživatele se neptá.
- **`withContext(Dispatchers.IO)`** – přepnutí korutiny na vlákno pro síť a soubory. (Dosud jsme v korutinách používali hlavně `delay`.)
- **`JSONObject`** – rozebrání JSON odpovědi, je součástí Androidu, nepotřebuje knihovnu.

## Pojmy

- **REST API** – server, kterému pošlu požadavek na určitou adresu a on vrátí data (ne webovou stránku).
- **JSON** – textový formát dat, dvojice `"klíč": hodnota`. Odpověď [JokeAPI](https://v2.jokeapi.dev/) (zkráceno):

```json
{
  "error": false,
  "setup": "Why are Assembly programmers always soaking wet?",
  "delivery": "They work below C-level."
}
```

## Jak to funguje

```kotlin
lifecycleScope.launch {                               // hlavní vlákno
    setLoading(true)                                  // ProgressBar, vypnout tlačítka
    try {
        val responseText = downloadText(JOKE_API_URL) // uvnitř Dispatchers.IO = na pozadí
        val json = JSONObject(responseText)           // zpět na hlavním vlákně
        val setup = json.getString("setup")           // hodnota podle klíče
        val delivery = json.getString("delivery")
        // … zobrazení
    } catch (e: IOException) {                        // síť / server
    } catch (e: JSONException) {                      // nečekaný obsah odpovědi
    } finally {
        setLoading(false)                             // vždy, i po chybě
    }
}
```

- **Proč ne na hlavním vlákně?** To kreslí UI. Čekání na server by aplikaci zmrazilo, proto Android síť na hlavním vlákně zakazuje (`NetworkOnMainThreadException`).
- **Proč `lifecycleScope`?** Když aktivita zanikne, korutina se zruší a nesahá na neexistující obrazovku.
- **Proč `finally`?** Kdyby se `ProgressBar` schovával jen na konci `try`, po chybě by se točil navždy.

**Ošetření chyb:**

| Situace | Výjimka | Co uvidí uživatel |
|---|---|---|
| vypnutý internet, nedostupný server, HTTP chyba | `IOException` | „Zkontroluj připojení…“ |
| server neodpoví do 10 s | `SocketTimeoutException` (druh `IOException`) | totéž |
| v JSONu chybí očekávané pole | `JSONException` | „Server poslal odpověď, které aplikace nerozumí“ |
| selže překlad | obojí | Toast, původní vtip zůstane |

## Překlad do češtiny – jaké jsou možnosti

| Možnost | Výhody | Nevýhody |
|---|---|---|
| **MyMemory API** (použito) | bez registrace a knihovny, stejný postup jako u vtipů | denní limit znaků, horší kvalita |
| ML Kit Translation | funguje offline | další knihovna, stahuje jazykový model |
| DeepL / Google Cloud | kvalitní | registrace a API klíč, který nesmí být v repozitáři |

- Text se vkládá přímo do adresy, proto `Uri.encode(joke)` – znaky jako `?`, `&` nebo `#` by ji jinak rozbily.
- Odpověď je **vnořený** JSON: `json.getJSONObject("responseData").getString("translatedText")`.
- Slovní hříčky překladač většinou zničí (*C-level* → „úroveň C“), proto zůstává vidět i originál.

## Proč ne Retrofit (wiki 016b)

Zadání chce projekt `016a` s `Dispatchers.IO`, proto `URL` + `JSONObject`. Pro srovnání:

| | `URL` + `JSONObject` (tady) | Retrofit + Gson |
|---|---|---|
| Převod JSONu | ručně po polích | automaticky do `data class` |
| Vlákna | `withContext(Dispatchers.IO)` | řeší `suspend` funkce Retrofitu |
| Knihovny | žádné | dvě navíc |
| Hodí se pro | 1–2 jednoduché dotazy | větší aplikace s mnoha adresami |

## Co jsem se naučil

- Stáhnout data z REST API na pozadí a zobrazit je v UI.
- Číst JSON včetně vnořených objektů.
- Rozlišit chybu sítě a chybu dat a vždy po sobě uklidit ve `finally`.
- Bezpečně vložit text do URL.

## Testování

Vyzkoušeno v emulátoru Pixel 8 (API 37): načtení, překlad, sdílení, historie, otočení displeje a režim Letadlo (při startu, načítání i překladu). Časový limit byl ověřen v dočasné kopii s adresou, která neodpovídá.

Jak vyvolat chybu ručně: zapnout **režim Letadlo** a stisknout *Načíst nový vtip*.

## Poznámky

- Základ je podle wiki 016a. Rozdíly: texty ve `strings.xml`, uložení stavu při otočení a **časový limit** – `URL(...).readText()` z wiki žádný nemá, takže u neodpovídajícího serveru by se čekalo velmi dlouho. Proto `openConnection()` s `connectTimeout` a `readTimeout`.
- Mustang tu není: zadání určuje téma i zdroj dat (vtipy nebo fakta o kočkách).
- Historie je jen v paměti, po úplném zavření aplikace zmizí. Pro trvalé uložení by se hodil DataStore ([`08bDataStore`](../08bDataStore)) nebo Room ([`09NoteApp`](../09NoteApp)).
- Vtipy jsou náhodné, stejný se může objevit znovu.
