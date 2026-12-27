# 17LbcTipovacka: LBC Tipovačka (semestrální práce)

**Zadání:** [Semestrální projekt](https://github.com/zizanek/github-tz-pma-2026/issues/20)  
**Návod pro hráče:** [wiki](https://github.com/vdoskar/github-vd-pma-2026/wiki/LBC-Tipovacka-navod-pro-hrace)  
**Návod pro správce:** [wiki](https://github.com/vdoskar/github-vd-pma-2026/wiki/LBC-Tipovacka-navod-pro-spravce)  
**Tutoriál:** [role a uzávěrka ve Firestore](https://github.com/vdoskar/github-vd-pma-2026/wiki/Tutorial-Firestore-role-a-uzaverka)  
**Návrh před programováním:** [NAVRH.md](NAVRH.md)

## Co aplikace dělá

Fanouškovská tipovačka zápasů Bílých Tygrů Liberec. Nahrazuje webovou verzi, ve které správce počítal pořadí a výsledky duelů ručně.

- Hráč se zaregistruje e-mailem a heslem. Role je hráč nebo správce.
- V každém kole tipuje zápas Liberce, tři střelce, druhý zápas a někdy doplňující otázku.
- Hráči jsou rozlosovaní do dvojic a v každém kole hrají duel proti jednomu soupeři.
- Speciální tipy jsou Tygří power-play (dvojnásobek bodů) a Tygr na střídačce (průměr kola, když hráč netipuje).
- Správce po zápase zadá výsledek. Body, duely i žebříček se spočítají samy a všem se hned překreslí.
- Žebříček jde zobrazit za celou sezónu i za jedno kolo.
- Notifikace upozorní na nové kolo, vyhodnocení a losování.

| Kolo | Tip | Žebříček | Zadání výsledku |
|---|---|---|---|
| <img src="docs/screenshots/round.png" width="190"> | <img src="docs/screenshots/tip.png" width="190"> | <img src="docs/screenshots/standings.png" width="190"> | <img src="docs/screenshots/result.png" width="190"> |

## Jak aplikaci předvést

V databázi je skutečný rozpis Liberce 2026/27 a k odehraným kolům smyšlené tipy (viz Ukázková data).

1. **Kolo:** otevře se kolo s nejbližší uzávěrkou. Klepnout na Tipovat, vyplnit a uložit.
2. **Duely a Žebříček:** ukázat rozlosování a pořadí sezóny.
3. **Profil, Správa, Kola:** otevřít kolo, které je po uzávěrce a svítí u něj Čeká. Klepnout na Zadat výsledek, vyplnit skóre, naklepat góly a asistence, uložit.
4. Vrátit se na **Žebříček**. Je přepočítaný a přišla notifikace.
5. Na druhém telefonu se žebříček změní bez obnovování. To je hlavní rozdíl proti webové verzi.
6. Stejný výsledek opravit a uložit znovu. Body se přepíšou, nepřičtou se dvakrát.

Kdyby žádné kolo po uzávěrce nečekalo, jde krok 3 ukázat opravou už vyhodnoceného kola.

## Ukázková data

| Skutečné | Smyšlené |
|---|---|
| zápasy, termíny a výsledky k 27. 12. 2026 | hráči tipovačky kromě správce |
| soupiska Liberce bez brankářů | všechny tipy, i správcovy u odehraných kol |
| | střelci gólů, asistence a body za otázky |

- Rozpis Liberce je z [webu klubu](https://www.hcbilitygri.cz/matches/MUZ), ostatní zápasy z [hokej.cz](https://www.hokej.cz/tipsport-extraliga/zapasy). V kódu je v `data/Schedule.kt`.
- Druhý zápas rozpis Liberce neurčuje, proto je vybraný ze stejného kola. U 2. kola je ze stejného dne a u 41. kola ze 46., protože jiný vhodný nebyl.
- Termíny se mohou změnit. Opraví se ve Správě u daného kola.
- Tlačítka ve Správě data smažou a vytvoří znovu. Smažou se tím i všechny ručně zadané tipy a výsledky.

## Co jsme použili a kde se to bralo

| Co | Předchozí úkol | K čemu je tady |
|---|---|---|
| Firestore, `addSnapshotListener` | [`10FirestoreTest`](../10FirestoreTest) | společná databáze a okamžité překreslení |
| Notifikace | [`10FirestoreTest`](../10FirestoreTest), wiki 010c | nové kolo, vyhodnocení, losování |
| Navigation Component, spodní lišta | [`13NavigationDemo`](../13NavigationDemo) | Kolo, Duely, Žebříček, Profil |
| Fragmenty | [`07fragmenty`](../07fragmenty) | čtyři hlavní obrazovky |
| RecyclerView, ListAdapter, Spinner | [`09NoteApp`](../09NoteApp) | seznamy, výběr kola a střelců |
| DataStore | [`08bDataStore`](../08bDataStore) | zapnutí notifikací v tomto telefonu |
| Výběr obrázku z galerie | [`11ImageToApp`](../11ImageToApp) | fotka hokejisty |
| AlertDialog, Intent s `putExtra` | [`14IntentsDialog`](../14IntentsDialog), [`09NoteApp`](../09NoteApp) | potvrzení, otevření kola |
| Korutiny a `Dispatchers.IO` | [`15RestApi`](../15RestApi) | čekání na odpověď serveru |

**Nové věci**, které v předchozích úkolech nebyly:

| Co | Proč |
|---|---|
| Firebase Authentication | účty a hesla. Vlastní ukládání hesel by nebylo bezpečné. |
| Bezpečnostní pravidla ([firestore.rules](firestore.rules)) | rozhodují na serveru, kdo co smí číst a měnit |
| Batch | víc zápisů najednou, uloží se buď všechny, nebo žádný |
| Podkolekce | tipy jsou uložené uvnitř svého kola |

## Struktura kódu

```
a17lbctipovacka/
  LoginActivity, RegisterActivity   přihlášení a registrace
  MainActivity                      spodní navigace, sledování novinek pro notifikace
  TipActivity, TipsActivity         můj tip, tipy všech po uzávěrce
  Notifications, Ui                 pomocné funkce
  ui/     čtyři fragmenty a společný RowAdapter pro seznamy
  admin/  obrazovky správce
  data/   třídy pro dokumenty z Firestore a výpočty
     Db          názvy kolekcí a čekání na odpověď
     Scoring     body za jeden tip
     Evaluation  vyhodnocení celého kola
     Draw        losování duelů
     Standings   žebříček sezóny
     Schedule    skutečný rozpis a soupiska
     DemoData    smyšlení hráči a tipy k rozpisu
```

## Databáze

| Kolekce | ID dokumentu | Co v ní je |
|---|---|---|
| `users` | ID účtu | přezdívka, role, kola s power-play |
| `skaters` | náhodné | soupiska: jméno, číslo, fotka |
| `rounds` | náhodné | zápasy, uzávěrka, otázka, výsledek, střelci |
| `rounds/{kolo}/tips` | ID hráče | tip jednoho hráče |
| `results` | kolo a hráč | body za kolo |
| `duels` | náhodné | dvojice a její výsledek |
| `info/draw` | pevné | kdy proběhlo losování |

ID tipu je ID hráče, proto nejde mít v jednom kole dva tipy. ID bodů se skládá z kola a hráče, proto opravené vyhodnocení starý záznam přepíše.

## Jak to funguje

### Přihlášení a role

E-mail a heslo ověřuje Firebase Authentication. Ta ale role nezná, proto se při registraci vytvoří ještě dokument v `users` s rolí `player`. Prvního správce je potřeba nastavit ručně v konzoli Firebase, další už povýší on v aplikaci.

Tlačítko Správa se hráči nezobrazí, ale to není ochrana. Skutečně zápis zakazují pravidla na serveru, takže by nepomohla ani upravená aplikace.

### Tip a uzávěrka

`TipActivity` uloží tip a seznam použitých power-play jedním batchem. Uzávěrku hlídají pravidla podle času serveru (`request.time`), takže nepomůže posunout si hodiny v telefonu. Stejná pravidla do uzávěrky nevydají tipy ostatních.

### Vyhodnocení kola

`Evaluation.evaluate` má tři kroky:

1. Každému, kdo tipoval, spočítá body přes `Scoring` a případně je zdvojnásobí.
2. Kdo netipoval, dostane průměr ostatních. Počítá se před zdvojnásobením. Po pěti použitích dostane 0.
3. Kolo, body i duely zapíše jedním batchem.

Počítá se v telefonu správce, protože výpočet na serveru (Cloud Functions) vyžaduje placený tarif.

### Losování

`Draw.create` používá systém každý s každým. Hráči si sednou kolem stolu, první zůstává a ostatní se po každém kole posunou o místo. Dvojice se zopakuje, až když spolu hráli všichni. Při lichém počtu má jeden hráč volno. Výhra v duelu je za 3 body, remíza za 1.

### Okamžitá aktualizace

Fragmenty v `onStart` zapnou `addSnapshotListener` a v `onStop` ho vypnou. Když správce uloží výsledek, Firestore pošle změnu všem otevřeným telefonům a seznam se překreslí.

### Notifikace

`MainActivity` sleduje kola a losování, dokud běží. Notifikace proto chodí, i když je aplikace na pozadí, ale ne po jejím úplném zavření. Na to by byla potřeba služba Firebase Cloud Messaging a server, který zprávy posílá.

### Fotky

Fotka se zmenší na šířku 200 bodů, převede na text (Base64) a uloží do dokumentu hokejisty. Dokument smí mít nejvýš 1 MB. Firebase Storage by byl vhodnější, ale vyžaduje placený tarif.

## Otázky ke zkoušce

**Proč Firestore a ne Room?** Room ukládá data jen v jednom telefonu. Tipovačku sdílí víc lidí.

**Proč je `google-services.json` v repozitáři?** Aplikace se bez něj nesestaví. Není to heslo, jen označuje projekt a je i v každém APK. Data chrání přihlášení a pravidla.

**Co by se stalo bez `listener.remove()`?** Listener by běžel dál a po zavření fragmentu by sahal na `binding`, který už je null. Aplikace by spadla.

**Proč batch?** Kdyby se zápis přerušil v půlce, část hráčů by měla nové body a část staré.

**Proč se kontroluje uzávěrka v aplikaci i na serveru?** V aplikaci kvůli pohodlí, aby se tlačítko schovalo. Na serveru kvůli bezpečnosti.

**Proč `Dispatchers.IO` v `Db.await`?** `Tasks.await` zastaví vlákno, dokud nepřijde odpověď. Na hlavním vlákně by obrazovka zamrzla.

**Proč `savedInstanceState == null` při načítání formuláře?** Po otočení displeje se aktivita vytvoří znovu. Bez podmínky by se rozepsané hodnoty přepsaly těmi z databáze.

**Proč se při vyhodnocení vynechá aktuální kolo z počtu power-play?** Aby šel výsledek opravit. Jinak by se už použitý power-play započítal podruhé.

**Proč má `matchPoints` podmínku na null?** Kolo bez zadaného skóre by jinak nešlo spočítat.

**Jak pomohla AI?** Aplikace vznikla s pomocí nástroje Claude Code podle vlastního návrhu a pravidel. Je potřeba umět vysvětlit, jak funguje a proč je takhle udělaná.

## Zprovoznění

1. Ve Firebase zapnout Authentication (Email/Password) a Firestore.
2. Obsah [firestore.rules](firestore.rules) vložit do Firestore Database, Rules a potvrdit Publish.
3. V aplikaci vytvořit účet.
4. V konzoli v kolekci `users` u svého dokumentu změnit `role` z `player` na `admin`.
5. V aplikaci v Profil, Správa vytvořit ukázková data.

## Testování

- Dočasným testem: bodování zápasů a střelců, losování pro 2 až 15 hráčů, pořadí v žebříčku.
- V emulátoru na dočasné kopii bez přihlášení: tipování včetně chybného zadání, power-play, vyhodnocení a jeho oprava, kola, hráči, fotka z galerie, otočení displeje, losování s lichým počtem hráčů, notifikace a mazání ukázkových dat. Body jednoho kola byly přepočítané ručně.
- V emulátoru se skutečným Firebase: registrace, role správce, vytvoření sezóny (52 kol, 30 vyhodnocených), uložení tipu, zobrazení kol, tipů, duelů a žebříčku.
- Zbývá vyzkoušet: běžný hráč bez role správce a současná změna na dvou telefonech.

## Poznámky

- Klubové logo se nepoužívá.
- Firebase BoM je verze 34. Řada 35 má přihlašování přeložené novějším Kotlinem, než je v šabloně projektu.
- Kdo se zaregistruje až po losování, začne hrát po novém rozlosování.
- Smazání hráče nesmaže jeho přihlašovací účet, ten se maže v konzoli Firebase.
