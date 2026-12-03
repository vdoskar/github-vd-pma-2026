# 07fragmenty – Mustangy (fragmenty)

**Zadání:** [Úkol 007 – Aplikace využívající fragmenty](https://github.com/zizanek/github-tz-pma-2026/issues/7)  
**Wiki:** [007 – Fragmenty](https://github.com/zizanek/github-tz-pma-2026/wiki/007-%E2%80%90-Fragmenty), [000h – Aktivity vs fragmenty](https://github.com/zizanek/github-tz-pma-2026/wiki/000h-%E2%80%90-Aktivity-vs-fragmenty)  

## Co aplikace dělá

Jedna obrazovka s nadpisem a dvěma tlačítky (**Mustang V8** / **Shelby**). Pod nimi je kontejner, ve kterém se přepíná obsah – `FragmentA` (V8) nebo `FragmentB` (Shelby), každý s obrázkem a popiskem.

## Co je nového oproti předchozím appkám

- **Fragmenty** – znovupoužitelné části UI uvnitř jedné aktivity (místo otevírání nových aktivit jako v `objednavkav2`).
- **`FragmentContainerView`** v `activity_main.xml` – „místo“, kam se fragmenty vkládají.
- **`supportFragmentManager` + transakce** (`beginTransaction().replace(...).commit()`).
- Minimalistický fragment – konstruktor s layoutem: `class FragmentA : Fragment(R.layout.fragment_a)` (bez boilerplate kódu, jak radí wiki).

## Jak to funguje

```kotlin
if (savedInstanceState == null) showFragment(FragmentA())   // výchozí fragment jen při prvním startu
binding.btnFragmentA.setOnClickListener { showFragment(FragmentA()) }
binding.btnFragmentB.setOnClickListener { showFragment(FragmentB()) }

private fun showFragment(fragment: Fragment) {
    supportFragmentManager.beginTransaction()
        .replace(R.id.fragmentContainer, fragment)   // nahradí obsah kontejneru
        .commit()
}
```

- Kontrola `savedInstanceState == null`: po otočení displeje FragmentManager fragment obnoví sám – bez kontroly by se přidal znovu.
- `binding` je zde lokální proměnná v `onCreate` (mimo `onCreate` není potřeba).

## Co jsem se naučil

- Rozdíl aktivita vs. fragment (fragment žije uvnitř aktivity, má vlastní layout i životní cyklus).
- Výměnu fragmentů přes `FragmentManager` a transakce.
- Proč hlídat `savedInstanceState` při vkládání fragmentů.

## Poznámky

- Fragmenty zde nemají vlastní logiku ani binding (jen statický layout). Plnohodnotné fragmenty s View Bindingem a back stackem jsou v [`08aSharedPref`](../08aSharedPref).
