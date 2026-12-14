# Přehled specifikací

- [Záměr a základní workflow podatelny](spec.md) – pojmy, role, stavy případu, kanály a otevřená rozhodnutí.
- [Případy a komunikace](cases-messages.spec.md) – návrh entit případů, zpráv, příloh, událostí, komunikačních protistran a kanálů.
- [Organizace a přístupy](organization.spec.md) – návrh entit odborů, operátorů, přiřazení a referentů včetně pravidel předávání případů.

## Hlavní vazby

- Případ má zprávy a události; historie zařazení odboru se rekonstruuje z událostí.
- Stav případu popisuje logické vyřizování; směr a technický stav přenosu jsou vlastnosti zprávy.
- Případ má neměnný kanál pro komunikaci s protistranou; konkrétní zpráva může používat jiný kanál, zejména při interní komunikaci s referentem.
- Kanál může určit výchozí odbor při zařazení; změna odboru kanál případu nemění.
- Zařazení případu pod odbor ovlivňuje viditelnost pro operátory.
- Předání referentovi vytváří odchozí zprávu; referent je definován v organizační specifikaci.
- Zpráva může obsahovat přílohy a odkazovat na komunikační protistranu.
- Příchozí zpráva případ nezakládá automaticky; operátor ji založí jako případ, připojí k případu, nebo odmítne.
- Případy ve stavu „nový“ nebo „otevřený“ lze předat přímo jinému odboru nebo vrátit do společné fronty bez odboru.
