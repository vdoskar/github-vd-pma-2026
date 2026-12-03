# 10FirestoreTest – Úkolovník (Firebase Firestore)

**Zadání:** [Úkol 010 – Aplikace využívající cloud databázi](https://github.com/zizanek/github-tz-pma-2026/issues/10)  
**Wiki:** [010a – Firebase a Firestore](https://github.com/zizanek/github-tz-pma-2026/wiki/010a-%E2%80%90-Firebase-a-Firestore), [010b – Shared Task List](https://github.com/zizanek/github-tz-pma-2026/wiki/010b-%E2%80%90-Firestore-app-%E2%80%90-Shared-Task-List), [010c – Notifikace](https://github.com/zizanek/github-tz-pma-2026/wiki/010c-%E2%80%90--%E2%80%90-Firestore-app-%E2%80%90-Shared-Task-List-%E2%80%90-Notifikace)  

## Co aplikace dělá

Sdílený seznam úkolů v cloudu:
- přidání úkolu (název + nepovinná poznámka),
- odškrtnutí jako hotový (CheckBox), smazání,
- **změny se v reálném čase propisují na všechna zařízení** se stejnou databází,
- když se úkol označí jako hotový, přijde **systémová notifikace**.

## Co je nového oproti `09NoteApp`

- **Cloudová databáze Firebase Firestore** místo lokální Room – data nejsou v telefonu, ale na serveru Google.
- Plugin `google-services` + soubor `google-services.json` (**necommituje se**, je v `.gitignore`).
- **Dokumentová (NoSQL) databáze**: kolekce `tasks_2026` → dokumenty s poli `title`, `completed`, `note` (ukládá se `Map`, ne entita).
- **Real-time listener** (`addSnapshotListener`) místo Room Flow.
- **Notifikace**: `NotificationChannel`, `NotificationCompat.Builder`, runtime oprávnění `POST_NOTIFICATIONS` (Android 13+).
- **Activity Result API** – `registerForActivityResult(RequestPermission())` pro žádost o oprávnění.
- Asynchronní operace přes `addOnFailureListener` (Task API Firebase), ne přes korutiny.

## Jak to funguje

**Připojení:**
```kotlin
tasks = FirebaseFirestore.getInstance().collection("tasks_2026")
```

**CRUD:**
- přidání: `tasks.add(mapOf("title" to title, "completed" to false, "note" to note))` – ID dokumentu vygeneruje Firestore,
- změna: `tasks.document(task.id).update("completed", completed)`,
- smazání: `tasks.document(task.id).delete()`,
- každá operace má `addOnFailureListener(this) { showError(...) }` → Toast + `Log.w`.

**Poslech změn (životní cyklus):**
- `onStart()` → `listenForTasks()` zaregistruje listener,
- `onStop()` → `taskListener?.remove()` – appka na pozadí neposlouchá a nespotřebovává data.
- V listeneru se dokumenty převedou na `Task` a pošlou do `adapter.submitList(...)`.

**Kdy poslat notifikaci:**
- Firestore nejdřív vrací lokální (cache / pending) verzi zápisu a pak potvrzenou ze serveru → používá se `MetadataChanges.INCLUDE`.
- Notifikace se pošle jen pro **potvrzenou** změnu (`!snapshot.metadata.isFromCache`, dokument bez `hasPendingWrites()`), když byl úkol předtím nehotový a teď je hotový (porovnání s `previousTasks`).
- Tím se nepošle notifikace pro zápis, který by server mohl odmítnout.

**Adapter (`TaskAdapter`):**
- Po kliknutí na CheckBox se vizuálně vrátí na původní stav a změnu pošle do Firestore – skutečný stav pak přijde zpět přes listener (jediný zdroj pravdy = databáze).

## Co jsem se naučil

- Napojit Android appku na Firebase projekt.
- Rozdíl mezi lokální SQL databází (Room) a cloudovou NoSQL (Firestore).
- Real-time synchronizaci a správné odregistrování listeneru podle životního cyklu.
- Vytvořit notifikační kanál, požádat o oprávnění a zobrazit notifikaci.
- Pracovat s metadaty snapshotu (cache vs. server, pending writes).

## Proč se notifikace liší od tutoriálu 010c

Návazné úkoly z issue #10 jsou splněné (atribut `note` + notifikace), ale notifikace **nejsou napsané 1:1 podle tutoriálu 010c**. Funkčně dělají totéž, řešení je jen odolnější vůči chybám:

| Tutoriál 010c | Tato aplikace | Proč |
|---|---|---|
| `detectChanges()` páruje úkoly podle `title` | páruje podle **ID dokumentu** (`task.id`) | Dva úkoly se stejným názvem by se v tutoriálu pomíchaly; ID je unikátní. |
| notifikace při jakékoli změně ve snapshotu | jen pro **potvrzené změny ze serveru** (`MetadataChanges.INCLUDE`, `isFromCache`, `hasPendingWrites()`) | Firestore nejdřív ukáže lokální zápis; kdyby ho server odmítl, přišla by notifikace o něčem, co se nestalo. |
| `previousTasks: List<Task>` | `Map<String, Task>` podle ID | Rychlé vyhledání starého stavu úkolu podle ID. |
| listener běží celou dobu | registrace v `onStart()`, `remove()` v `onStop()` | Appka na pozadí neposlouchá změny a nespotřebovává data. |
| `ActivityCompat.requestPermissions(..., 1001)` | `registerForActivityResult(RequestPermission())` | Activity Result API je současná doporučená náhrada (bez request kódů). |
| `snapshots.toObjects(Task::class.java)` | ruční převod `document.getString(...)` | `Task` nemusí mít výchozí hodnoty / prázdný konstruktor a chybějící pole se ošetří přes `orEmpty()` / `?: false`. |
| kontrola `Build.VERSION.SDK_INT >= 33` / `>= O` | bez kontroly verze | `minSdk = 34`, takže `NotificationChannel` i `POST_NOTIFICATIONS` jsou vždy k dispozici. |
| ikona `ic_launcher_foreground`, ID notifikace z času | vlastní `ic_task_done`, notifikace s tagem `task.id` | Opakované dokončení téhož úkolu notifikaci nahradí, místo aby se hromadily. |

## Poznámky

- Bez vlastního `app/google-services.json` (stažený z Firebase Console) projekt nejde sestavit.
- Pro spuštění musí být ve Firestore povolená pravidla pro čtení/zápis do kolekce `tasks_2026`.
