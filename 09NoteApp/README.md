# 09NoteApp – Poznámkovník (Room DB)

**Zadání:** [Úkol 009 – Aplikace využívající Room DB](https://github.com/zizanek/github-tz-pma-2026/issues/9)  
**Wiki:** [009a – Room](https://github.com/zizanek/github-tz-pma-2026/wiki/009a-%E2%80%90-Room) + tutoriál [009b](https://github.com/zizanek/github-tz-pma-2026/wiki/009b-%E2%80%90-Room-%E2%80%90-Tutori%C3%A1l-%E2%80%90-%C4%8D%C3%A1st-01) – [009i](https://github.com/zizanek/github-tz-pma-2026/wiki/009i-%E2%80%90-Room-%E2%80%90-Tutori%C3%A1l-%E2%80%90-%C4%8D%C3%A1st-08)  

## Co aplikace dělá

Poznámkovník s plnými **CRUD** operacemi nad lokální databází:
- **Seznam** poznámek (RecyclerView), nejnovější nahoře,
- **Vyhledávání** v názvu i obsahu (SearchView),
- **Přidání** (FAB → `AddNoteActivity`) – název, obsah, kategorie, datum vytvoření,
- **Úprava** (ikona tužky → `EditNoteActivity`),
- **Smazání** (ikona koše).

## Co je nového oproti předchozím appkám

- **Room** – ORM nad SQLite (verze `androidx.room3`), generování kódu přes **KSP** (`ksp(...)` v gradle).
- Balíček **`data/`** oddělující databázovou vrstvu: `Note` (Entity), `NoteDao`, `NoteHubDatabase`, `NoteHubDatabaseInstance`.
- **RecyclerView + `ListAdapter` + `DiffUtil`** – efektivní seznam, překreslí se jen změněné položky.
- **Flow z databáze** – seznam se aktualizuje automaticky po každé změně v DB.
- **Migrace databáze** (verze 1 → 2: přidání sloupců `createdAt`, `category`).
- **FloatingActionButton**, `SearchView`, `Spinner` s kategoriemi ze `string-array`.
- Ukládání stavu UI při otočení: `onSaveInstanceState` (hledaný text, datum vytvoření, vybraná kategorie).
- Extension funkce `Spinner.showNoteCategories()` – sdílená logika pro přidání i úpravu.

## Jak to funguje

**Datová vrstva (`data/`):**
- `Note` – `@Entity(tableName = "note_table")`, `@PrimaryKey(autoGenerate = true)`; `@ColumnInfo(defaultValue = ...)` kvůli migraci.
- `NoteDao` – rozhraní s dotazy:
  - `@Insert`, `@Update`, `@Delete` jako `suspend` funkce (běží v korutině),
  - `getAllNotes(): Flow<List<Note>>` a `searchNotes(query)` – vracejí **Flow** (sledovatelný proud dat),
  - hledání bez ohledu na velikost písmen: `instr(lower(title), lower(:query)) > 0`.
- `NoteHubDatabase` – `@Database(entities = [Note::class], version = 2)`.
- `NoteHubDatabaseInstance` – **singleton**: `@Volatile` + `synchronized`, aby v celé appce existovala jen jedna instance DB i při přístupu z více vláken.

**Hlavní obrazovka (`MainActivity`):**
```kotlin
lifecycleScope.launch {
    repeatOnLifecycle(Lifecycle.State.STARTED) {         // sbírá jen když je appka viditelná
        searchQuery.collectLatest { query ->              // při změně hledání zruší předchozí sběr
            val notes = if (query.isBlank()) noteDao.getAllNotes() else noteDao.searchNotes(query)
            notes.collect { adapter.submitList(it) }      // každá změna v DB → nový seznam
        }
    }
}
```
- `MutableStateFlow` drží hledaný text; `SearchView` ho mění v `onQueryTextChange`.
- Adapter dostává lambdy `onEditClick` / `onDeleteClick` – kliknutí řeší aktivita, ne adapter.

**Přidání / úprava:**
- Validace: prázdný název/obsah → Toast a konec.
- `AddNoteActivity` – `CoroutineScope(Dispatchers.IO).launch { insert }` a pak `withContext(Dispatchers.Main) { finish() }` (UI se smí měnit jen na hlavním vlákně).
- `EditNoteActivity` – dostane `EXTRA_NOTE_ID` přes Intent, načte poznámku `getNoteById`, uloží přes `note.copy(...)` + `update`. Pokud poznámka mezitím zmizela (`update` vrátí 0 řádků), zobrazí hlášku a zavře se.

## Co jsem se naučil

- Architekturu Room: Entity → DAO → Database → singleton instance.
- `suspend` funkce a dispatchery (`IO` pro DB, `Main` pro UI).
- Reaktivní UI přes Flow (`collect`, `collectLatest`, `repeatOnLifecycle`).
- RecyclerView s ListAdapterem a DiffUtil.
- Migrace schématu databáze bez ztráty dat.
- Uchování stavu formuláře při otočení displeje.

## Poznámky

- `AddNoteActivity` používá `CoroutineScope(Dispatchers.IO)` (dle tutoriálu), ostatní místa `lifecycleScope` – `lifecycleScope` je bezpečnější, protože se zruší se zánikem aktivity.
- Kategorie `General` je v DB uložená jako text; `string-array` má `translatable="false"`.
- Zadání chce později dvojjazyčnost a filtrování podle štítků/kategorií – zatím hotové je hledání a kategorie, překlady ne.
