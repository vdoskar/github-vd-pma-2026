# 11ImageToApp – Mustang garáž (obrázek z galerie)

**Zadání:** [Úkol 011 – Image to App](https://github.com/zizanek/github-tz-pma-2026/issues/11)  
**Wiki:** [011 – Image to App](https://github.com/zizanek/github-tz-pma-2026/wiki/011-%E2%80%90-Image-to-App)  

## Co aplikace dělá

- Tlačítko **Vybrat obrázek** otevře systémový výběr souborů (jen obrázky) a vybranou fotku zobrazí v `ImageView`.
- **Rozšíření (vlastní nápady):**
  1. **Otočit** – otočí zobrazený obrázek o 90°.
  2. **Sdílet** – pošle obrázek do jiné aplikace (Gmail, Messenger, Drive…).
- Vybraný obrázek i natočení přežijí otočení displeje.

## Co je nového oproti předchozím appkám

- **Activity Result API pro výběr obsahu** – `registerForActivityResult(ActivityResultContracts.GetContent())`.
  - Výběr obstará systém, aplikace **nepotřebuje žádné oprávnění** v manifestu.
  - Výsledkem je `Uri` (adresa souboru), ne soubor samotný.
- `ImageView.setImageURI(uri)` – zobrazení obrázku z Uri.
- **Implicitní Intent** `ACTION_SEND` + `Intent.createChooser(...)` – sdílení do libovolné aplikace (oproti explicitnímu Intentu v `objednavkav2`, kde jsme přesně věděli, kterou aktivitu otevřít).
- `FLAG_GRANT_READ_URI_PERMISSION` – dočasné právo pro cílovou aplikaci obrázek přečíst.
- Vlastnost `View.rotation` – otočení jen zobrazení, soubor se nemění.
- Uložení `Uri` do `Bundle` v `onSaveInstanceState` (`putParcelable` / `BundleCompat.getParcelable`).

## Jak to funguje

```kotlin
val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
    uri?.let { rotation = 0f; showImage(it) }   // null = uživatel výběr zrušil
}
binding.btnTakeImage.setOnClickListener { getContent.launch("image/*") }   // filtr: jen obrázky
```

- `showImage(uri)` – zapamatuje si Uri, nastaví obrázek a natočení a zapne tlačítka Otočit / Sdílet (dokud není obrázek, jsou vypnutá).
- **Otočit:** `rotation = (rotation + 90f) % 360f` → `binding.ivImage.rotation = rotation`.
- **Sdílet:** `Intent(ACTION_SEND)` s `type = "image/*"` a `EXTRA_STREAM = uri`, zabalený do `createChooser`.

## Testování v emulátoru

Pokud v emulátoru nejsou fotky: přetáhni libovolný `.jpg`/`.png` myší na okno emulátoru → uloží se do *Downloads* a objeví se ve výběru.

## Co jsem se naučil

- Získat obrázek od uživatele bez oprávnění přes Activity Result API.
- Rozdíl explicitní vs. implicitní Intent.
- Sdílet obsah s jinými aplikacemi a předat jim právo číst Uri.
- Uchovat stav (Uri, natočení) při otočení displeje.

## Poznámky

- Základ (layout, `GetContent`, `setImageURI`) je podle wiki 011. Texty jsou ve `strings.xml` (wiki je má natvrdo).
- Další nápady na rozšíření (lze zapracovat do #14): filtry (černobílá / sepia přes `ColorMatrix`), ořez, přidání textu do obrázku, zobrazení informací o souboru (název, velikost, rozlišení), uložení upraveného obrázku.
