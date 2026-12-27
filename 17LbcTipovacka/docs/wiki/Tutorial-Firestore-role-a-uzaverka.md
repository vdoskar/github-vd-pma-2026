# Tutoriál: role a uzávěrka ve Firestore bez vlastního serveru

Ukážeme si, jak ve Firestore zařídit tři věci, které nejde bezpečně vyřešit jen v aplikaci:

1. správce smí víc než běžný uživatel,
2. po uzávěrce už nejde nic odeslat,
3. cizí odpovědi jsou do uzávěrky tajné.

Hodí se to pro tipovačku, hlasování, kvíz nebo odevzdávání úkolů. Příklady jsou zjednodušené z aplikace [LBC Tipovačka](https://github.com/vdoskar/github-vd-pma-2026/tree/main/17LbcTipovacka).

**Co už je potřeba umět:** základní práci s Firestore (kolekce, dokument, `set`, `addSnapshotListener`).

## Proč nestačí kontrola v aplikaci

První nápad bývá schovat tlačítko:

```kotlin
binding.btnTip.visibility = if (round.isClosed) View.GONE else View.VISIBLE
```

To je v pořádku kvůli pohodlí, ale není to ochrana:

- Uživatel si v telefonu posune hodiny a uzávěrka pro něj ještě nenastala.
- Aplikaci jde upravit, nebo Firestore zavolat úplně bez ní. Údaje z `google-services.json` jsou v každém APK.

Rozhodovat proto musí server. Firestore na to má **bezpečnostní pravidla** (Security Rules). Vyhodnotí se u každého požadavku ještě předtím, než se cokoliv přečte nebo zapíše.

## Krok 1: Přihlášení

Pravidla musí poznat, kdo se ptá. V konzoli Firebase otevři **Authentication, Sign-in method** a zapni **Email/Password**. Do `app/build.gradle.kts` přidej knihovnu:

```kotlin
implementation(platform("com.google.firebase:firebase-bom:34.12.0"))
implementation("com.google.firebase:firebase-firestore")
implementation("com.google.firebase:firebase-auth")
```

## Krok 2: Návrh databáze

| Dokument | Pole |
|---|---|
| `users/{uid}` | `nick`, `role` (`player` nebo `admin`) |
| `rounds/{id}` | `number`, `deadline` (datum a čas) |
| `rounds/{id}/tips/{uid}` | tip jednoho hráče |

Důležité jsou dvě věci:

- **ID dokumentu je ID uživatele.** Pravidlo pak jednoduše porovná, jestli dokument patří tomu, kdo se ptá. Navíc nejde mít v jednom kole dva tipy.
- **`deadline` se ukládá jako `Date`, ne jako text.** Firestore z něj udělá typ Timestamp, který jde v pravidlech porovnat s časem.

## Krok 3: Registrace

Authentication zná jen e-mail a heslo, roli ne. Po založení účtu proto vytvoříme ještě dokument v `users`:

```kotlin
FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
    .addOnSuccessListener(this) { result ->
        val user = mapOf("nick" to nick, "role" to "player")
        // ID dokumentu = ID účtu
        FirebaseFirestore.getInstance()
            .collection("users").document(result.user!!.uid)
            .set(user)
    }
```

V kódu je napevno `player`. Upravená aplikace by ale mohla poslat `admin`, proto to musí hlídat i pravidla.

## Krok 4: Pravidla pro role

V konzoli otevři **Firestore Database, Rules**. Začneme pomocnými funkcemi a uživateli:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    function signedIn() {
      return request.auth != null;
    }

    function isAdmin() {
      return signedIn()
        && get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin';
    }

    match /users/{userId} {
      allow read: if signedIn();
      allow create: if (signedIn() && request.auth.uid == userId
                        && request.resource.data.role == 'player')
                    || isAdmin();
      allow update: if (signedIn() && request.auth.uid == userId
                        && request.resource.data.diff(resource.data).affectedKeys()
                             .hasOnly(['nick']))
                    || isAdmin();
      allow delete: if isAdmin();
    }

    // sem přijde krok 5
  }
}
```

Co se tu děje:

| Zápis | Význam |
|---|---|
| `request.auth.uid` | kdo se ptá, ověřuje to Firebase |
| `resource.data` | dokument, jak je teď v databázi |
| `request.resource.data` | dokument, jak by vypadal po zápisu |
| `get(...)` | přečte jiný dokument, tady roli toho, kdo se ptá |
| `diff(...).affectedKeys().hasOnly(['nick'])` | změnit se smí jen přezdívka |

Kdyby poslední podmínka chyběla, každý by si mohl změnit `role` na `admin`. Je to nejčastější chyba v aplikacích s rolemi.

**Kde vzít prvního správce?** V aplikaci to schválně nejde. V konzoli otevři dokument uživatele a přepiš `role` na `admin`. Pro konzoli pravidla neplatí. Další správce už může povýšit on.

## Krok 5: Pravidla pro uzávěrku

```
    match /rounds/{roundId} {
      allow read: if signedIn();
      allow write: if isAdmin();

      match /tips/{userId} {
        function deadline() {
          return get(/databases/$(database)/documents/rounds/$(roundId)).data.deadline;
        }

        // Svůj tip vidím vždy, cizí až po uzávěrce
        allow read: if signedIn()
                    && (request.auth.uid == userId || request.time > deadline());

        // Zapsat jde jen svůj tip a jen do uzávěrky
        allow write: if signedIn()
                     && request.auth.uid == userId
                     && request.time <= deadline();
      }
    }
```

- `request.time` je **čas serveru**. Hodiny v telefonu na něj nemají vliv.
- Uzávěrka se čte z kola. Když ji správce posune, pravidlo hned platí s novým časem.
- `write` znamená vytvoření, úpravu i smazání. Po uzávěrce tedy nejde tip ani smazat.

Nakonec klikni na **Publish**. Změna se může projevit až za chvíli.

## Krok 6: Zápis v aplikaci

Zamítnutý zápis skončí chybou `PERMISSION_DENIED`. Aplikace s ní musí počítat, protože uzávěrka může nastat, zatímco má uživatel otevřený formulář:

```kotlin
val db = FirebaseFirestore.getInstance()
val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

db.collection("rounds").document(roundId)
    .collection("tips").document(uid)
    .set(tip)
    .addOnSuccessListener(this) {
        Toast.makeText(this, R.string.tip_saved, Toast.LENGTH_SHORT).show()
        finish()
    }
    .addOnFailureListener(this) { error ->
        val rejected = error is FirebaseFirestoreException
            && error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
        val message = if (rejected) R.string.tip_rejected else R.string.save_failed
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
```

Tlačítko po uzávěrce schováme také, ale už jen kvůli pohodlí.

## Krok 7: Vyzkoušení pravidel

V konzoli je u pravidel nástroj **Rules Playground**. Vybereš operaci, cestu k dokumentu a přihlášeného uživatele a uvidíš, jestli by požadavek prošel. Vyzkoušej aspoň tohle:

| Situace | Má projít |
|---|---|
| hráč zapíše svůj tip před uzávěrkou | ano |
| hráč zapíše svůj tip po uzávěrce | ne |
| hráč zapíše tip pod cizím ID | ne |
| hráč čte cizí tip před uzávěrkou | ne |
| hráč čte cizí tip po uzávěrce | ano |
| hráč si změní roli na `admin` | ne |
| nepřihlášený čte cokoliv | ne |

Ty zamítnuté jsou důležitější. Že povolené věci fungují, se pozná při běžném používání.

## Na co si dát pozor

**Pravidla nejsou filtr.** Když si aplikace před uzávěrkou řekne o všechny tipy v kole, Firestore nevrátí jen ten její. Zamítne celý dotaz. Do uzávěrky proto čti konkrétní dokument `tips/{uid}` a celou kolekci až potom.

**Tip se může na chvíli ukázat, i když ho server odmítne.** `addSnapshotListener` ukazuje místní zápis hned a po zamítnutí ho vrátí zpátky. Úspěch proto hlas až v `addOnSuccessListener`.

**Bez internetu se nezavolá ani úspěch, ani chyba.** Zápis čeká na připojení. Když se telefon připojí až po uzávěrce, server ho odmítne, protože počítá čas doručení.

**Každé `get()` v pravidlech se počítá jako čtení** a jejich počet na jeden požadavek je omezený. Pro roli a uzávěrku to stačí.

**Test mode není pro ostrý provoz.** Do vypršení povoluje čtení i zápis všem.

## Shrnutí

| Co hlídáme | Kde | Čím |
|---|---|---|
| kdo se ptá | server | `request.auth.uid` |
| role | server | `get()` na dokument uživatele |
| zákaz povýšit sám sebe | server | `affectedKeys().hasOnly(...)` |
| uzávěrka | server | `request.time` |
| schované tlačítko | aplikace | jen pohodlí |

Celá pravidla z aplikace: [firestore.rules](https://github.com/vdoskar/github-vd-pma-2026/blob/main/17LbcTipovacka/firestore.rules)

**Dokumentace:** [Get started with Security Rules](https://firebase.google.com/docs/firestore/security/get-started), [Rules conditions](https://firebase.google.com/docs/firestore/security/rules-conditions), [Rules and queries](https://firebase.google.com/docs/firestore/security/rules-query)
