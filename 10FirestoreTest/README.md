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

## Poznámky

- Bez vlastního `app/google-services.json` (stažený z Firebase Console) projekt nejde sestavit.
- Pro spuštění musí být ve Firestore povolená pravidla pro čtení/zápis do kolekce `tasks_2026`.
