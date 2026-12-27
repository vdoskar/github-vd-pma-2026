# 14IntentsDialog – Rychlé akce (implicitní Intenty a AlertDialog)

**Zadání:** [Úkol 015 – Implicitní Intenty a AlertDialog](https://github.com/zizanek/github-tz-pma-2026/issues/15)  
**Wiki:** [015 – Implicitní Intenty a AlertDialog](https://github.com/zizanek/github-tz-pma-2026/wiki/015-%E2%80%90-Implicitn%C3%AD-Intenty-a-AlertDialog)  

## Co aplikace dělá

- **Otevřít web Mustangu** – potvrzovací dialog *Ano / Zrušit*, po *Ano* se otevře prohlížeč.
- **Vytočit číslo** – dialog se seznamem 3 kontaktů, po výběru se otevře číselník s předvyplněným číslem.
- **Sdílet text** – napsaný text se pošle do jiné aplikace. Prázdné pole → dialog s upozorněním a tlačítkem *OK*.
- **Rozšíření ze zadání:**
  1. **Mapa** – zobrazí Autodrom Most (okruh, kde se dá s Mustangem jezdit).
  2. **E-mail** – otevře e-mailovou aplikaci s adresou půjčovny a předvyplněným předmětem.

| Hlavní obrazovka | Potvrzovací dialog | Výběrový dialog | Informační dialog |
|---|---|---|---|
| <img src="docs/screenshots/main.png" width="190"> | <img src="docs/screenshots/dialog-web.png" width="190"> | <img src="docs/screenshots/dialog-contacts.png" width="190"> | <img src="docs/screenshots/dialog-empty.png" width="190"> |

## Co je nového oproti předchozím appkám

- **`AlertDialog`** – modální okno: dokud uživatel nezareaguje, s obrazovkou pod ním nejde pracovat. (Toast a Snackbar jen informují a samy zmizí.)
- **Další akce implicitních Intentů:** `ACTION_VIEW`, `ACTION_DIAL`, `ACTION_SENDTO`. `ACTION_SEND` už byl v [`11ImageToApp`](../11ImageToApp), tam se sdílel obrázek, tady text.
- **Ošetření `ActivityNotFoundException`** – v telefonu nemusí být aplikace, která akci umí.

## Explicitní vs. implicitní Intent

| | Explicitní | Implicitní |
|---|---|---|
| Co zadám | konkrétní aktivitu (`SummaryActivity::class.java`) | akci a data (`ACTION_VIEW` + adresa) |
| Kdo vybere cíl | já v kódu | Android podle nainstalovaných aplikací |
| K čemu | přechod mezi obrazovkami vlastní aplikace | spolupráce s jinými aplikacemi |
| Příklad v repu | [`objednavkav2`](../objednavkav2) | tato aplikace |

## Jak to funguje

**Použité Intenty** – o tom, co se otevře, rozhoduje akce společně se začátkem adresy:

| Tlačítko | Akce | Data | Otevře |
|---|---|---|---|
| Web | `ACTION_VIEW` | `https://…` | prohlížeč |
| Číslo | `ACTION_DIAL` | `tel:1230` | číselník |
| Mapa | `ACTION_VIEW` | `geo:0,0?q=Autodrom%20Most` | mapy |
| E-mail | `ACTION_SENDTO` | `mailto:…` + `EXTRA_SUBJECT` | e-mail |
| Sdílet | `ACTION_SEND` | `type = "text/plain"` + `EXTRA_TEXT` | výběr aplikací |

**Tři typy dialogů** – všechny se skládají přes `AlertDialog.Builder` a zobrazí až po `.show()`:

```kotlin
// 1. potvrzovací – dvě tlačítka
.setPositiveButton(R.string.yes) { _, _ -> /* provede akci */ }
.setNegativeButton(R.string.cancel, null)          // null = jen zavřít

// 2. výběrový – seznam; 'which' je index kliknuté položky
.setItems(contacts) { _, which -> val selectedNumber = numbers[which] }

// 3. informační – jediné tlačítko
.setPositiveButton(R.string.ok, null)
```

- **Kontakty** jsou dvě pole ve `strings.xml` (`contact_names`, `contact_numbers`). Musí mít **stejné pořadí**, protože je spojuje jen index `which`.
- **`return@setOnClickListener`** ukončí jen listener – při prázdném textu se tak nepokračuje ke sdílení.
- **`Uri.encode(...)`** převede mezery a diakritiku na tvar povolený v adrese (`Autodrom Most` → `Autodrom%20Most`).
- **`startIntent(intent)`** – vlastní pomocná funkce, obaluje `startActivity` do `try / catch`. Když žádná vhodná aplikace není, ukáže Toast a aplikace nespadne.

## Proč nejsou potřeba žádná oprávnění

Aplikace nic nedělá sama, jen předá požadavek jiné aplikaci a poslední krok potvrdí uživatel. `ACTION_DIAL` číslo pouze předvyplní. Kdyby se mělo volat rovnou (`ACTION_CALL`), bylo by potřeba oprávnění `CALL_PHONE`.

## Co jsem se naučil

- Spouštět jiné aplikace přes implicitní Intenty a vědět, co je akce, data a extra.
- Tři typy `AlertDialogu` a kdy který použít.
- Rozdíl `ACTION_DIAL` vs. `ACTION_CALL` a `ACTION_SEND` vs. `ACTION_SENDTO`.

## Testování

Vyzkoušeno v emulátoru Pixel 8 (API 37): všechna tlačítka, *Zrušit* i *Ano*, prázdný text i text ze samých mezer. Mapy a Gmail se otevřely, ale protože v emulátoru není přihlášený účet, zobrazily úvodní obrazovku. **Hledané místo a předvyplněný předmět je potřeba ověřit na telefonu s přihlášeným účtem.**

## Poznámky

- Základ je podle wiki 015. Rozdíly: texty jsou ve `strings.xml` (wiki je má natvrdo), téma je Mustang, navíc `ScrollView` a ošetření chybějící aplikace.
- Číslo půjčovny je testovací číslo z wiki a e-mail je na ukázkové doméně `example.com`. Čísla 1230 a 112 jsou skutečná – **při zkoušení nemačkat Volat**.
- Android 17 v emulátoru místo vlastního titulku *„Sdílet zprávu přes:“* ukazuje svůj text („Sharing text“).
- Otevřený dialog se při otočení displeje zavře (aktivita se vytvoří znovu). Rozepsaný text v poli zůstane.
