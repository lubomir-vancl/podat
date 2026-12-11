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

Případ má více zpráv a více záznamů historie akcí. Aktuální odbor je uložen na případu; samostatná entita historie zařazení se nenavrhuje. Historii přeřazení lze rekonstruovat z událostí případu. Zda a jak lze měnit odbor u otevřených či vyřízených případů zůstává otevřené.

## Message (Zpráva)

Reprezentuje jednu příchozí nebo odchozí zprávu.

Navržené údaje:

- identifikátor a vazba na případ;
- směr komunikace (příchozí/výstupní), samostatně od kanálu;
- kanál (v první verzi e-mail; do budoucna například webový formulář, datová schránka nebo integrační endpoint);
- technický stav přenosu, pokud se vztahuje na daný směr a kanál; například výstupní e-mail může být „k odeslání“ nebo „odeslaný“, zatímco příchozí zpráva nemá obecný vícestavový workflow;
- odesílatel, příjemci, předmět a časy přijetí či odeslání;
- obsah zprávy s možností odlišit textovou a HTML podobu;
- identifikátor zprávy v externím systému, pokud existuje.

Zpráva může mít více příloh. Předání referentovi vytváří výstupní zprávu navázanou na případ a na cílového referenta. Příchozí reakce může být připojena k existujícímu případu, čímž se vyřízený případ znovu otevře. Technický stav odeslání zprávy nemění logický stav případu.

U podání přes webový formulář se e-mailová adresa pro odpověď eviduje jako kontaktní údaj protistrany nebo zprávy. Systém může vytvořit samostatnou automatickou potvrzovací e-mailovou zprávu navázanou na případ. Povinnost či volitelnost tohoto potvrzení zůstává otevřená; ověřování adresy není v rozsahu současného návrhu.

## Attachment (Příloha)

Reprezentuje soubor připojený ke zprávě.

Navržené údaje: identifikátor, vazba na zprávu, název souboru, typ obsahu, velikost a odkaz na uložený obsah. Limit velikosti, povolené typy a konkrétní úložiště se určí později.

## CaseEvent (Událost případu)

Reprezentuje záznam v logu akcí případu, například vytvoření, změnu stavu, přiřazení odboru nebo předání referentovi. Události jsou zdrojem historie případu, včetně historie jeho zařazení.

Navržená pole:

- identifikátor;
- vazba na případ;
- typ události;
- aktér (operátor, referent nebo systém);
- čas události jako samostatné časové pole, aby bylo možné podle něj filtrovat a řadit;
- volitelná doplňující data jako JSON řetězec;
- případná vazba na dotčenou zprávu.

U události změny odboru doplňující JSON obsahuje identifikátor původního a nového odboru; hodnota `null` může označovat nezařazený stav. Konkrétní názvy klíčů a schéma JSON se stanoví později. Přesný obsah ostatních událostí a jejich viditelnost se dopracují v návaznosti na pravidla auditu a oprávnění.

## CommunicationParty (Komunikační protistrana)

Volitelná společná reprezentace osob, organizací a externích systémů, které komunikují s úřadem. Případ a zpráva na ni mohou odkazovat. Konkrétní identifikátory a ověřování protistrany je třeba navrhnout podle podporovaných kanálů.

## Vztahy

- jeden případ má více zpráv;
- jedna zpráva patří napevno právě k jednomu případu;
- jedna zpráva může mít více příloh;
- jeden případ má více událostí, ze kterých lze rekonstruovat historii zařazení;
- případ nebo zpráva mohou odkazovat na komunikační protistranu;
- zpráva předaná referentovi může odkazovat na cílového referenta z organizační specifikace.
