# 01composehodkostkou – Hod kostkou (Jetpack Compose verze)

**Zadání:** [Úkol 003 – Hod kostkou – XML a Jetpack Compose](https://github.com/zizanek/github-tz-pma-2026/issues/3)  
**Wiki:** [003 – Hod kostkou](https://github.com/zizanek/github-tz-pma-2026/wiki/003-%E2%80%90-Hod-kostkou)  
**Dvojče:** [`01hodkostkou`](../01hodkostkou) – stejná appka v XML.  

## Co aplikace dělá

Stejná funkce jako XML verze: tlačítko **Hodit**, krátká animace, výsledek 1–6. Cílem je porovnat dva přístupy k UI.

## Co je nového – deklarativní UI

- **Žádný XML layout.** UI se píše v Kotlinu jako funkce s anotací `@Composable`.
- `MainActivity` dědí z `ComponentActivity` a volá `setContent { MaterialTheme { DiceApp() } }`.
- V `build.gradle.kts` je zapnuté `compose = true` + plugin `kotlin.compose` a Compose BOM.
- **Stav (state)** místo ručního přepisování view:
  - `var diceValue by rememberSaveable { mutableIntStateOf(1) }` – přežije i otočení displeje,
  - `var isRolling by remember { mutableStateOf(false) }` – jen po dobu života composable.
  - Při změně stavu se UI **samo překreslí** (recomposition).
- `rememberCoroutineScope()` – korutiny uvnitř composable.
- `Modifier` řetězec: `fillMaxSize().background(...).safeDrawingPadding().padding(24.dp)` – `safeDrawingPadding()` nahrazuje ruční WindowInsets listener z XML verze.
- `stringResource(R.string...)` – texty už jsou ve `strings.xml` (včetně parametru `%1$d`).
- `semantics { contentDescription = ... }` – čtečka obrazovky přečte hodnotu kostky.
- `@Preview` – náhled přímo v Android Studiu bez spuštění emulátoru.

## XML vs. Compose – srovnání

| | XML (`01hodkostkou`) | Compose (tato appka) |
|---|---|---|
| Kde je UI | `activity_main.xml` | funkce `DiceApp()` v Kotlinu |
| Změna textu | `diceView.text = ...` | změním stav `diceValue`, UI se překreslí |
| Přístup k prvkům | `findViewById` | není potřeba |
| Okraje systémových lišt | `setOnApplyWindowInsetsListener` | `Modifier.safeDrawingPadding()` |

## Co jsem se naučil

- Princip deklarativního UI a recompozice.
- `remember` vs. `rememberSaveable`.
- Že Compose nepotřebuje View Binding ani `findViewById`.

## Poznámky

- Ve zbytku předmětu se pokračuje v XML (šablona *Empty Views Activity*), Compose byl jen pro srovnání.
