# Přehled specifikací

- [Záměr a základní workflow podatelny](spec.md) – pojmy, role, stavy případu a otevřená rozhodnutí.
- [Případy a komunikace](cases-messages.spec.md) – návrh entit případů, zpráv, příloh, událostí a historie zařazení.
- [Organizace a přístupy](organization.spec.md) – návrh entit odborů, operátorů, přiřazení a referentů.

## Hlavní vazby

- Případ má zprávy, události a historii zařazení odboru.
- Zařazení případu pod odbor ovlivňuje viditelnost pro operátory.
- Předání referentovi vytváří odchozí zprávu; referent je definován v organizační specifikaci.
- Zpráva může obsahovat přílohy a odkazovat na komunikační protistranu.
- Pravidla změny odboru a oprávnění k přímému předání zůstávají otevřená v [základní specifikaci](spec.md).
