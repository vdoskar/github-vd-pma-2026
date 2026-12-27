# LBC Tipovačka: návod pro správce

Správa je v **Profil, Správa**. Vidí ji jen hráči s rolí správce.

## Začátek sezóny

1. **Soupiska Liberce:** přidej hokejisty, ze kterých se vybírají střelci. Fotka je nepovinná.
2. **Hráči tipovačky:** počkej, až se všichni zaregistrují. Hráče bez účtu můžeš přidat ručně, ale nebude moct tipovat.
3. **Losování duelů:** zadej počet kol sezóny a potvrď.

Když se někdo přidá později, spusť losování znovu. Vyhodnocená kola zůstanou, ostatní se vylosují nově.

## Nové kolo

1. **Kola, Přidat.** Číslo se nabídne samo.
2. Vyplň začátek ve tvaru `27.12.2026 18:00`. Prázdná uzávěrka znamená den předem ve 22:00.
3. Vyplň týmy obou zápasů.
4. Doplňující otázka je nepovinná. K otázce zadej nejvyšší počet bodů.
5. Ulož. Hráči se spuštěnou aplikací dostanou notifikaci.

## Vyhodnocení kola

Jde až po uzávěrce.

1. **Kola**, vybrat kolo, **Zadat výsledek**.
2. Vyplň konečné skóre obou zápasů.
3. U hokejistů klepáním přidej góly a asistence. Po devítce se počítadlo vrátí na nulu.
4. Pod soupiskou jsou odpovědi na doplňující otázku, u nich naklepej body.
5. **Uložit a vyhodnotit.** Body, duely i žebříček se spočítají samy.

## Opravy

| Co opravit | Jak |
|---|---|
| Špatný výsledek | Zadat výsledek znovu a uložit. Body se přepíšou. |
| Termín nebo týmy | Upravit kolo a uložit. |
| Přezdívka nebo role | Hráči tipovačky, vybrat hráče. |
| Zrušené kolo | Smazat kolo. Smažou se i tipy a body. |

Vyhodnocenému kolu nejde změnit číslo, protože podle něj jsou přiřazené duely. Vlastní účet nejde smazat ani mu odebrat roli, aby tipovačka nezůstala bez správce.

## První správce

Prvního správce nastaví majitel projektu v konzoli Firebase: Firestore Database, kolekce `users`, dokument hráče, pole `role` změnit na `admin`.

## Ukázková data

Tlačítko **Vytvořit ukázková data** přidá skutečný rozpis Liberce 2026/27 se soupiskou a k němu smyšlené hráče a tipy. Trvá to asi minutu, obrazovku nech otevřenou. Funguje jen s prázdnými koly a soupiskou. **Smazat ukázková data** odstraní smyšlené hráče, soupisku a kola a také celé losování, proto ho v běžící sezóně nepoužívej.
