# Přehled specifikací

- [Záměr a základní workflow podatelny](spec.md) – pojmy, role, stavy případu, kanály a otevřená rozhodnutí.
- [Případy a komunikace](cases-messages.spec.md) – návrh entit případů, zpráv, příloh a událostí, ze kterých lze rekonstruovat historii zařazení.
- [Organizace a přístupy](organization.spec.md) – návrh entit odborů, operátorů, přiřazení a referentů.

## Hlavní vazby

- Případ má zprávy a události; historie zařazení odboru se rekonstruuje z událostí.
- Stav případu popisuje logické vyřizování; směr a technický stav přenosu jsou vlastnosti zprávy.
- Zařazení případu pod odbor ovlivňuje viditelnost pro operátory.
- Předání referentovi vytváří odchozí zprávu; referent je definován v organizační specifikaci.
- Zpráva může obsahovat přílohy a odkazovat na komunikační protistranu.
- Pravidla změny odboru a oprávnění k přímému předání zůstávají otevřená v [základní specifikaci](spec.md).
