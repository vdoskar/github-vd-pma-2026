# 18ToastSnackbar: Toast a Snackbar

**Zadání:** [Úkol 006 - Aplikace využívající Toast a Snackbar](https://github.com/zizanek/github-tz-pma-2026/issues/6)

## Co aplikace dělá

- **Zobrazit Toast** ukáže obyčejnou krátkou zprávu.
- **Zobrazit Toast s vlastní ikonou** ukáže zprávu s ikonou auta a vlastním pozadím.
- **Rezervovat Mustang** změní stav na obrazovce a ukáže Snackbar. Tlačítko Zrušit rezervaci vrátí.

| Toast | Toast s ikonou | Snackbar |
|---|---|---|
| <img src="docs/screenshots/toast.png" width="190"> | <img src="docs/screenshots/toast-icon.png" width="190"> | <img src="docs/screenshots/snackbar.png" width="190"> |

## Rozdíl mezi zprávami

| | Toast | Snackbar | AlertDialog |
|---|---|---|---|
| Tlačítko | ne | jedno | až tři |
| Zmizí sám | ano | ano (s `LENGTH_INDEFINITE` ne) | ne |
| Blokuje obrazovku | ne | ne | ano |
| Patří k | systému, zůstane i po zavření aktivity | obrazovce, zmizí s ní | obrazovce |
| Kdy použít | drobná informace | výsledek akce, kterou jde vrátit | rozhodnutí uživatele |
| V repozitáři | [`09NoteApp`](../09NoteApp) | [`08bDataStore`](../08bDataStore) | [`14IntentsDialog`](../14IntentsDialog) |

## Jak to funguje

**Toast:** `Toast.makeText(context, text, délka).show()`. Bez `show()` by se nic neukázalo.

**Ikona u Toastu:** Android u obyčejného Toastu ukazuje ikonu aplikace a jinou nastavit nejde. Jsou dvě možnosti:

1. Změnit ikonu celé aplikace (`ic_launcher`).
2. Vytvořit Toast s vlastním layoutem. Tak to dělá `showIconToast()`: načte `toast_icon.xml` přes View Binding a vloží ho do `toast.view`.

`toast.view` je od Androidu 11 zastaralé, proto je u funkce `@Suppress("DEPRECATION")`. Dokud je aplikace na obrazovce, funguje. Z pozadí Android vlastní Toast nezobrazí.

**Snackbar:** `Snackbar.make(view, text, délka)`. Potřebuje view z obrazovky, protože se kreslí do ní. `setAction` přidá tlačítko.

## Použití ve větším projektu

Zadání chce obě komponenty použít i v komplikovanější aplikaci. Jsou v [`08bDataStore`](../08bDataStore): po uložení nastavení se ukáže Snackbar a jeho tlačítko zobrazí Toast.

## Otázky ke zkoušce

**Proč má Snackbar jako první parametr view a Toast context?** Snackbar je součást obrazovky, Toast zobrazuje systém.

**Kdy raději Snackbar než Toast?** Když má uživatel mít možnost reagovat, třeba vrátit smazání.

**Proč ne AlertDialog?** Zastavil by práci, dokud ho uživatel nezavře. Na pouhou informaci je to moc.

## Testování

V emulátoru Pixel 8 (API 37): všechna tři tlačítka a zrušení rezervace.

## Poznámky

- Stav rezervace se neukládá, po otočení displeje je auto zase volné.
- Barvy a ikona aplikace jsou ze šablony Android Studia.
