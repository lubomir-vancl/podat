# Specifikace entit: případy a komunikace

Tento dokument navrhuje doménové entity pro případy a zprávy. Jde o logický návrh, ne o hotové databázové schéma. Neurčuje nevyřešené přechody workflow ani databázové typy, indexy a technické detaily úložiště.

## Case (Případ)

Reprezentuje jednu související věc vyřizovanou podatelnou.

Navržené údaje:

- identifikátor;
- aktuální stav: nový, otevřený, řešený, vyřízený nebo odmítnutý;
- aktuální odbor, nepovinný;
- komunikační protistrana nebo odkaz na ni, pokud je známa;
- čas založení a poslední změny.

Případ má více zpráv, více záznamů historie akcí a historii zařazení. Aktuální odbor je jen současný stav; minulá zařazení se zachovávají v historii. Zda a jak lze měnit odbor u otevřených či vyřízených případů zůstává otevřené.

## Message (Zpráva)

Reprezentuje jednu příchozí nebo odchozí zprávu.

Navržené údaje:

- identifikátor a vazba na případ;
- směr komunikace (příchozí/odchozí);
- typ/kanál, v první verzi e-mail;
- stav zprávy; přesné hodnoty a přechody jsou otevřené;
- odesílatel, příjemci, předmět a časy přijetí či odeslání;
- obsah zprávy s možností odlišit textovou a HTML podobu;
- identifikátor zprávy v externím systému, pokud existuje.

Zpráva může mít více příloh. Předání referentovi vytváří odchozí zprávu navázanou na případ a na cílového referenta. Příchozí reakce může být připojena k existujícímu případu, čímž se vyřízený případ znovu otevře.

## Attachment (Příloha)

Reprezentuje soubor připojený ke zprávě.

Navržené údaje: identifikátor, vazba na zprávu, název souboru, typ obsahu, velikost a odkaz na uložený obsah. Limit velikosti, povolené typy a konkrétní úložiště se určí později.

## CaseEvent (Událost případu)

Reprezentuje záznam v logu akcí případu, například vytvoření, změnu stavu, přiřazení odboru nebo předání referentovi.

Navržené údaje: identifikátor, vazba na případ, typ akce, čas, aktér (operátor, referent nebo systém), případná vazba na dotčenou zprávu a stručné doplňující údaje. Přesný obsah logu a jeho viditelnost se dopracují v návaznosti na pravidla auditu a oprávnění.

## CaseDepartmentAssignment (Historie zařazení případu)

Zachycuje současné i předchozí zařazení případu pod odbor, včetně případného zařazení bez odboru.

Navržené údaje: identifikátor, vazba na případ, odbor (nepovinný pro nezařazenou/společnou frontu), začátek a konec platnosti, aktér a případný důvod změny. Tato entita umožní zachovat historii, i když se změní aktuální odbor. Neurčuje, kdo smí přeřazení provést ani zda se smí přímo předat jinému odboru.

## CommunicationParty (Komunikační protistrana)

Volitelná společná reprezentace osob, organizací a externích systémů, které komunikují s úřadem. Případ a zpráva na ni mohou odkazovat. Konkrétní identifikátory a ověřování protistrany je třeba navrhnout podle podporovaných kanálů.

## Vztahy

- jeden případ má více zpráv;
- jedna zpráva patří právě k jednomu případu;
- jedna zpráva může mít více příloh;
- jeden případ má více událostí a záznamů historie zařazení;
- případ nebo zpráva mohou odkazovat na komunikační protistranu;
- zpráva předaná referentovi může odkazovat na cílového referenta z organizační specifikace.
