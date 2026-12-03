# 13NavigationDemo – Navigation Component

**Zadání:** [Úkol 013 – Navigace](https://github.com/zizanek/github-tz-pma-2026/issues/13)  
**Wiki:** [013a – Navigace – možnosti](https://github.com/zizanek/github-tz-pma-2026/wiki/013a-%E2%80%90--Navigace-%E2%80%90-mo%C5%BEnosti-v-Android-aplikace), [013b – Navigace – ukázka](https://github.com/zizanek/github-tz-pma-2026/wiki/013b-%E2%80%90--Navigace-%E2%80%90-uk%C3%A1zka)  

## Co aplikace dělá

Čtyři obrazovky (**Home, Profile, Settings, About**). Mezi nimi se dá přepínat třemi způsoby a všechny jsou propojené:
- **spodní lišta** (`BottomNavigationView`) s ikonami,
- **vysouvací boční menu** (`NavigationView` v `DrawerLayout`) – hamburger ikona nebo tažení z levého okraje,
- **horní lišta** (`MaterialToolbar`) – zobrazuje název aktuální obrazovky.

## Co je nového oproti `07fragmenty` a `08aSharedPref`

Dřív jsme fragmenty přepínali **ručně** (`supportFragmentManager.beginTransaction().replace(...)`, `addToBackStack`, `popBackStack`). Teď to dělá **Navigation Component**:
- Knihovny `navigation-fragment-ktx` a `navigation-ui-ktx` (2.10.2) v `app/build.gradle.kts`.
- **`res/navigation/nav_graph.xml`** – mapa všech obrazovek a jejich názvů (`android:label` → titulek v Toolbaru), `app:startDestination` = výchozí obrazovka.
- **`NavHostFragment`** (`FragmentContainerView` s `app:navGraph`) – kontejner, který fragmenty sám vyměňuje.
- **`NavController`** – „řidič“ navigace; `setupWithNavController` napojí lištu, menu i Toolbar jedním řádkem.
- **`res/menu/`** – `bottom_menu.xml` (s ikonami) a `drawer_menu.xml`.
- **`DrawerLayout`** jako kořen layoutu.
- **`AppBarConfiguration`** + `onSupportNavigateUp()` – hamburger ikona na hlavních obrazovkách.
- Fragmenty v podbalíčku `ui/`.

## Jak to funguje

**Klíčové pravidlo:** `android:id` položek v menu se **musí shodovat** s `android:id` fragmentů v `nav_graph.xml` (`homeFragment`, `profileFragment`…). Podle toho Navigation Component pozná, kterou obrazovku otevřít – nepíše se žádný `setOnItemSelectedListener`.

```kotlin
val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
navController = navHost.navController
setSupportActionBar(binding.toolbar)

appBarConfiguration = AppBarConfiguration(
    setOf(R.id.homeFragment, R.id.profileFragment, R.id.settingsFragment, R.id.aboutFragment),
    binding.drawerLayout              // hamburger otevírá tento drawer
)
setupActionBarWithNavController(navController, appBarConfiguration)  // titulek + hamburger
binding.bottomNav.setupWithNavController(navController)              // spodní lišta
binding.drawerNav.setupWithNavController(navController)              // boční menu
```

- Všechny 4 obrazovky jsou v `AppBarConfiguration` jako **top-level** → v Toolbaru je všude hamburger (ne šipka zpět).
- Téma aplikace je `NoActionBar`, proto vlastní `MaterialToolbar` + `setSupportActionBar`.
- Fragmenty jsou minimální (`class HomeFragment : Fragment(R.layout.fragment_home)`), stejně jako v `07fragmenty`.

## Přehled navigačních prvků (wiki 013a)

| Prvek | Kdy použít | V této appce |
|---|---|---|
| Bottom Navigation | 3–5 hlavních sekcí | ano |
| Navigation Drawer | hodně sekcí, doplňkové funkce | ano |
| App Bar (Toolbar) | titulek, zpět, akce | ano |
| TabLayout | kategorizovaný obsah | ne |
| NavigationRail | tablety / velké displeje | ne |
| Navigation Component | doporučený standard | ano (řídí vše) |

## Co jsem se naučil

- Navigační graf a NavController místo ručních fragment transakcí.
- Napojit BottomNavigationView, NavigationView a Toolbar na jeden NavController.
- Proč musí sedět ID v menu a v navigačním grafu.
- Rozdíl mezi top-level obrazovkou (hamburger) a podřízenou (šipka zpět).

## Poznámky

- Kód je podle wiki 013b. Rozdíly: texty a názvy obrazovek jsou ve `strings.xml`, balíček je `com.example.a13navigationdemo` (wiki: `com.example.myapp013anavigationdemo`), fragmenty bez vygenerovaného boilerplate kódu.
- Obě menu mají stejné položky (jako ve wiki). V reálné appce by drawer obsahoval i doplňkové položky (Nápověda, Odhlášení…).
