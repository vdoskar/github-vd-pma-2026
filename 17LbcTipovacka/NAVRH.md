# LBC Tipovačka: návrh semestrální práce

Aplikace pro partu fanoušků Bílých Tygrů Liberec. Hráči tipují zápasy, v každém kole hrají duel proti jednomu soupeři a aplikace sama počítá body a žebříček. Nahrazuje [současnou webovou verzi](https://lbctipovacka-kdsyx.glide.page/dl/ddecb1), kde se výsledky a pořadí přepisují ručně.

U zkoušky poběží skutečný rozpis Liberce 2026/27 se smyšlenými hráči a tipy.

## Pravidla

**V každém kole se tipuje**
1. výsledek zápasu Liberce
2. tři liberečtí střelci
3. výsledek druhého vybraného zápasu
4. doplňující otázka, pokud ji správce zadá

**Body za výsledek zápasu** (sčítají se)

| Trefa | Body |
|---|---|
| vítěz | 5 |
| rozdíl skóre | 2 |
| přesný počet gólů jednoho týmu | 1 |
| přesný výsledek | celkem 8 |

**Body za střelce:** 5 za každý gól a 2 za každou asistenci tipovaného hráče.

**Doplňující otázka:** body každému hráči zadá správce.

**Speciální tipy**
- Tygří power-play: 4x za sezónu, body za kolo se zdvojnásobí.
- Tygr na střídačce: 5x za sezónu. Kdo netipuje, dostane průměr bodů ostatních. Od šestého vynechání má 0 bodů.

**Duel:** výhra 3 body, remíza 1 bod pro oba, prohra 0. Podle těchto bodů je sezónní žebříček, při shodě rozhoduje součet bodů z tipů.

### Upřesnění pravidel
- Počítá se konečný výsledek zápasu včetně prodloužení a nájezdů.
- Průměr pro střídačku se počítá jen z hráčů, kteří tipovali, před zdvojnásobením, a zaokrouhlí se na celé číslo.
- Uzávěrku zadává správce, předvyplní se den před zápasem ve 22:00.
- Při lichém počtu hráčů má jeden v kole volno a za duel nic nedostane.

## Obrazovky

**Přihlášení a registrace:** e-mail, heslo a přezdívka.

**Hráč** (spodní navigace)
| Obrazovka | Obsah |
|---|---|
| Kolo | zápasy, uzávěrka, formulář tipu, můj soupeř. Po uzávěrce tipy ostatních. |
| Duely | rozpis a výsledky po kolech |
| Žebříček | celá sezóna, nebo vybrané kolo |
| Profil | zbývající power-play a střídačky, pravidla, odhlášení |

**Správce** (navíc tlačítko Správa v Profilu)
- kola: vytvořit, upravit, zadat výsledek a střelce
- losování duelů na celou sezónu
- hráči tipovačky: přezdívka a role
- soupiska Liberce: jméno, číslo, fotka

## Databáze (Firestore)

| Kolekce | Pole |
|---|---|
| `users/{uid}` | nick, role (`player` nebo `admin`), kola s power-play |
| `skaters/{id}` | name, number, photo |
| `rounds/{id}` | number, deadline, oba zápasy (týmy a skóre), góly a asistence, otázka, evaluated |
| `rounds/{id}/tips/{uid}` | tipy výsledků, tři střelci, odpověď, powerPlay |
| `results/{kolo a hráč}` | body za jednotlivé části, celkem, jestli šlo o střídačku |
| `duels/{id}` | číslo kola, dva hráči, jejich body, vyhodnoceno |

**Automatický výpočet:** když správce uloží výsledek, aplikace spočítá body všech hráčů i duely a uloží je najednou (`batch`). Žebříček se skládá z duelů a přes `addSnapshotListener` se všem ihned překreslí. Oprava výsledku spočítá kolo znovu.

**Bezpečnostní pravidla** hlídá Firebase, ne aplikace:
- tip smí zapsat jen jeho autor a jen do uzávěrky
- cizí tipy jdou číst až po uzávěrce
- kola, výsledky, duely a soupisku mění jen správce
- roli si nikdo nemůže změnit sám, prvního správce nastavím ručně v konzoli

## Z čeho se staví

| Část | Předchozí úkol |
|---|---|
| Firestore, listener, notifikace | `10FirestoreTest` |
| Fragmenty a spodní navigace | `13NavigationDemo`, `07fragmenty` |
| Seznamy (RecyclerView) | `09NoteApp` |
| Výběr fotky z galerie | `11ImageToApp` |
| Dialogy | `14IntentsDialog` |
| Náhodné losování | `12aRandomApp` |
| Nastavení notifikací | `08bDataStore` |

**Nové:** Firebase Authentication (přihlášení a role) a bezpečnostní pravidla Firestore.

## Omezení první verze
- Notifikace chodí jen při spuštěné aplikaci. Skutečný push by potřeboval server a placený tarif Firebase.
- Fotky se zmenší a ukládají přímo do Firestore, dokument má limit 1 MB.
- Výsledky zápasů zadává správce, nestahují se.

## Postup
1. projekt, přihlášení, registrace, role
2. kola a soupiska (správce)
3. tipování a uzávěrka
4. vyhodnocení, duely, žebříček
5. notifikace, fotky, vzhled
6. ukázková data, README, wiki pro hráče a pro správce, podepsané APK
