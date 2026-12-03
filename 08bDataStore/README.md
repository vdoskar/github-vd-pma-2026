# 08bDataStore – Mustang profil B (DataStore)

**Zadání:** [Úkol 008 – Ukládání dat (SharedPreferences vs. DataStore)](https://github.com/zizanek/github-tz-pma-2026/issues/8)  
**Wiki:** [008a – Ukládání dat – úvod](https://github.com/zizanek/github-tz-pma-2026/wiki/008a-%E2%80%90-Ukl%C3%A1d%C3%A1n%C3%AD-dat-%E2%80%90-%C3%BAvod), [008c – Data Store](https://github.com/zizanek/github-tz-pma-2026/wiki/008c-%E2%80%90-Ukl%C3%A1d%C3%A1n%C3%AD-dat-%28Data-Store%29)  
**Dvojče:** [`08aSharedPref`](../08aSharedPref) – stejná appka se SharedPreferences.  

## Co aplikace dělá

Stejné UI jako verze A (profil řidiče + garáž + přehled), ale ukládání běží přes **Preferences DataStore** a aplikace během 3sekundového ukládání **nezamrzne** – v garáži jde dál přepínat Mustang, točí se `ProgressBar`.

## Co je nového oproti `08aSharedPref`

- Knihovna `androidx.datastore:datastore-preferences` (přidaná do `build.gradle.kts`).
- **Asynchronní ukládání v korutinách** – `viewLifecycleOwner.lifecycleScope.launch { ... }`.
- `delay(3000)` místo `Thread.sleep(3000)` → hlavní vlákno zůstává volné.
- Čtení přes **Flow**: `dataStore.data.first()`.
- **Typované klíče** (`stringPreferencesKey`, `booleanPreferencesKey`) místo holých stringů.
- **Snackbar** s akcí (tlačítko *Zpět* uvnitř Snackbaru) místo pouhého Toastu.
- Ošetření chyb `try / catch (IOException)` a `finally` pro obnovení UI.
- `ProgressBar` + vypínání tlačítek během ukládání.

## Jak to funguje

**Definice (top-level v `SettingsFragment.kt`):**
```kotlin
val Context.dataStore by preferencesDataStore(name = "driver_profile") // jediná instance pro celý proces
val DRIVER_NAME_KEY = stringPreferencesKey("DRIVER_NAME")
val SPORT_MODE_KEY = booleanPreferencesKey("SPORT_MODE")
```
- `Context.dataStore` je *extension property* – k DataStore se dostanu z libovolného `Context` (`requireContext().dataStore`), sdílí ho oba fragmenty.

**Čtení:**
```kotlin
val preferences = requireContext().dataStore.data.first()  // první (aktuální) hodnota z Flow
binding.etDriverName.setText(preferences[DRIVER_NAME_KEY] ?: "")
```
- Tlačítko **Uložit** je zapnuté až po načtení dat (aby se nepřepsala prázdnými hodnotami).

**Zápis:**
```kotlin
delay(3000)                                   // simulace pomalé práce – UI dál reaguje
requireContext().dataStore.edit { prefs ->    // atomický zápis mimo hlavní vlákno
    prefs[DRIVER_NAME_KEY] = currentName
    prefs[SPORT_MODE_KEY] = currentSport
}
```
- Ve `finally` se používá `_binding?.let { ... }` – pokud uživatel mezitím fragment opustil, view už neexistuje a nesmí se na něj sahat.

## SharedPreferences vs. DataStore

| | SharedPreferences (A) | DataStore (B) |
|---|---|---|
| Vlákno | synchronní `commit()` na UI vlákně | korutiny, mimo UI vlákno |
| Během 3 s ukládání | appka zamrzne | appka reaguje, točí se ProgressBar |
| Klíče | holé stringy | typované klíče |
| Chyby | `commit()` vrátí `false` | výjimka `IOException` |
| Čtení | přímo hodnota | `Flow` (lze i sledovat změny) |

## Co jsem se naučil

- Používat Preferences DataStore a proč je to doporučená náhrada SharedPreferences.
- `viewLifecycleOwner.lifecycleScope` ve fragmentu (korutina se zruší se zánikem view).
- Snackbar s akcí, ProgressBar, ošetření chyb při I/O.

## Poznámky

- Akce *Zpět* ve Snackbaru je jen ukázková (zobrazí Toast), zápis nevrací – stejně jako ve vzoru učitele.
