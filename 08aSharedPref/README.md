# 08aSharedPref – Mustang profil A (SharedPreferences)

**Zadání:** [Úkol 008 – Ukládání dat (SharedPreferences vs. DataStore)](https://github.com/zizanek/github-tz-pma-2026/issues/8)  
**Wiki:** [008a – Ukládání dat – úvod](https://github.com/zizanek/github-tz-pma-2026/wiki/008a-%E2%80%90-Ukl%C3%A1d%C3%A1n%C3%AD-dat-%E2%80%90-%C3%BAvod), [008b – SharedPreferences](https://github.com/zizanek/github-tz-pma-2026/wiki/008b-%E2%80%90-Ukl%C3%A1d%C3%A1n%C3%AD-dat-%28SharedPreferences%29)  
**Dvojče:** [`08bDataStore`](../08bDataStore) – stejná appka s DataStore.  

## Co aplikace dělá

Profil řidiče Mustangu:
- **SettingsFragment** – jméno řidiče (`EditText`) + přepínač *sportovní režim* (`SwitchMaterial`), tlačítko **Uložit**.
- „Garáž“ – tlačítko přepíná obrázek V8 / Shelby. Neukládá se, slouží jen k **testu odezvy UI** během ukládání.
- **DashboardFragment** – zobrazí uložený profil, tlačítko zpět do nastavení.

Data přežijí zavření aplikace.

## Co je nového oproti předchozím appkám

- **Trvalé ukládání dat** – `SharedPreferences` (klíč–hodnota v XML souboru v soukromé složce appky).
- **Fragmenty s View Bindingem** (pattern `_binding` / `binding` + `onDestroyView`).
- **Back stack fragmentů** – `addToBackStack(null)` a návrat přes `parentFragmentManager.popBackStack()`.
- Edge-to-edge s `SystemBarStyle.dark(...)` a insets i pro klávesnici (`WindowInsetsCompat.Type.ime()`).
- `Toast` pro potvrzení uložení.

## Jak to funguje

**Čtení:**
```kotlin
val sharedPref = requireActivity().getSharedPreferences("DriverProfile", Context.MODE_PRIVATE)
binding.etDriverName.setText(sharedPref.getString("DRIVER_NAME", ""))
binding.switchSportMode.isChecked = sharedPref.getBoolean("SPORT_MODE", false)
```

**Zápis:**
```kotlin
val editor = sharedPref.edit()
editor.putString("DRIVER_NAME", currentName)
editor.putBoolean("SPORT_MODE", currentSport)
Thread.sleep(3000)          // ZÁMĚRNĚ: simulace pomalého disku na hlavním vlákně
val saved = editor.commit() // synchronní zápis – vrací true/false
```

- **Hlavní pointa úkolu:** `Thread.sleep(3000)` + `commit()` běží na **hlavním (UI) vlákně** → aplikace na 3 s **zamrzne** (nejde ani přepnout Mustang v garáži). Porovnej s verzí B.
- `commit()` = synchronní, vrací výsledek; `apply()` = asynchronní, nic nevrací.

**Binding ve fragmentu:**
```kotlin
private var _binding: FragmentSettingsBinding? = null
private val binding get() = _binding!!
override fun onDestroyView() { super.onDestroyView(); _binding = null }
```
- View fragmentu může zaniknout dřív než fragment samotný → binding se uvolní v `onDestroyView`, aby nevznikl memory leak.

## Co jsem se naučil

- Ukládat jednoduchá data (String, Boolean) přes SharedPreferences.
- Proč nedělat pomalé operace na hlavním vlákně (zamrznutí UI, hrozba ANR).
- Správný životní cyklus View Bindingu ve fragmentu.
- Navigaci mezi fragmenty s back stackem.

## Poznámky

- Klíče `"DriverProfile"`, `"DRIVER_NAME"`, `"SPORT_MODE"` jsou stringy opakované ve dvou fragmentech – stejné názvy klíčů používá i verze B.
