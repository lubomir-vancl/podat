# AGENTS.md – Pravidla projektu a Spec-Driven Development (SDD)

Tento repozitář používá metodiku **Spec-Driven Development (SDD)**. Žádný produkční kód nesmí vznikat bez jasné specifikace, kontroly vazeb mezi oblastmi a schváleného technického plánu.

---

## 1. Struktura specifikací a přehled oblastí
- `specs/index.md` (nebo `specs/README.md`) – přehled všech doménových oblastí, jejich specifikací a hlavních vazeb.
- `specs/<oblast>.spec.md` – specifikace jednotlivých oblastí aplikace (např. `employees.spec.md`, `departments.spec.md`, `projects.spec.md`).
- `specs/plan.md` – aktuální technický plán a rozlišení primárně měněné oblasti vs. dotčených oblastí.
- `specs/tasks.md` – rozpad implementace na malé, testovatelné úkoly (`[ ]` / `[x]`).

---

## 2. Povinný pracovní postup (Workflow)

Při každém novém požadavku nebo změně specifikace postupuj striktně v těchto fázích a **nikdy nepřeskakuj k psaní kódu**:

### Fáze 1: Kontrola specifikace, vazeb mezi oblastmi a vyjasnění (Clarify)
1. Přečti přehled oblastí (`specs/index.md` / `specs/README.md`, pokud existuje) a cílovou specifikaci v `specs/`.
2. Pokud jde o úpravu existující specifikace, spusť `git diff specs/` a zjisti přesný rozsah změn.
3. **Analýza vazeb a dopadů napříč oblastmi (Cross-Domain Check):**
   - Vyhledej ostatní specifikace v `specs/`, které odkazují na stejné entity, ID, události, API kontrakty nebo databázové tabulky.
   - Ověř, zda změna nenarušuje referenční integritu, pravidla mazání/stavů, validační pravidla nebo veřejné kontrakty jiných oblastí.
   - Zkontroluj, zda mezi souvisejícími specifikacemi nevznikají rozpory (např. rozdílná pravidla pro existenci/mazání záznamu nebo chybové kódy).
4. Zkontroluj samotnou specifikaci z hlediska vnitřních rozporů, chybějících okrajových případů (edge cases) a nejasných vstupů/výstupů.
5. **STOP PRAVIDLO:** Pokud najdeš jakoukoli nejednoznačnost, rozpor mezi specifikacemi nebo nejasný dopad na jinou oblast, **NEPŘEDPOKLÁDEJ** a **NEGENERUJ KÓD**. Vypiš stručný očíslovaný seznam konkrétních otázek (včetně dotčených oblastí) a čekej na odpověď uživatele.
6. Po zodpovězení otázek nejprve navrhni doplnění odpovědí do příslušné specifikace (případně aktualizaci vazeb v souvisejících specifikacích).

### Fáze 2: Technický plán a rozpad úkolů (Plan & Tasks)
1. Teprve když je specifikace i její návaznost na ostatní oblasti bez nejasností, vytvoř nebo aktualizuj `specs/plan.md`:
   - explicitně odděl **primárně upravovanou oblast** od **dotčených oblastí/závislostí**,
   - u každé dotčené oblasti uveď, zda se mění jen integrační bod/validace, nebo i její vlastní logika/schéma,
   - uveď dotčené komponenty, rozhraní/API, datové modely, migrace a rizika.
2. Vytvoř nebo aktualizuj `specs/tasks.md` jako seznam malých, logicky uspořádaných a ověřitelných kroků (`- [ ] ...`), rozdělený podle oblastí/vrstev tam, kde to dává smysl.
3. **STOP PRAVIDLO:** Před úpravou zdrojového kódu předlož souhrn plánu, dopadů napříč oblastmi a úkolů ke schválení uživateli. Kód začni upravovat až po explicitním potvrzení.

### Fáze 3: Implementace, integrace a testy (Implement & Verify)
1. Realizuj úkoly ze `specs/tasks.md` postupně jeden po druhém.
2. Drž se striktně schváleného rozsahu – nepřidávej nepožadované funkce ani neplánovaný refaktoring v sousedních oblastech.
3. Pro každou novou nebo změněnou funkcionalitu i mezidoménovou vazbu napiš nebo uprav automatizované testy (včetně scénářů chybových stavů a vazeb mezi entitami).
4. Po dokončení úkolu označ položku v `specs/tasks.md` jako hotovou (`- [x]`).

---

## 3. Ověření před dokončením (Definition of Done)
Úkol považuj za dokončený teprve tehdy, když:
- [ ] Jsou implementovány všechny body ze schváleného `specs/tasks.md`.
- [ ] Vazby a kontrakty mezi dotčenými oblastmi jsou konzistentní v kódu i ve specifikacích.
- [ ] Všechny existující i nové testy (včetně integračních / vazebních) procházejí bez chyb.
- [ ] Projekt lze bez chyb zkompilovat / sestavit.
- [ ] Na konci vypíšeš přehled upravených oblastí a souborů, výsledky testů a připomeneš, že je vše připraveno pro `git commit`.

---

## 4. Technické zásady a styl kódu
- Preferuj explicitní, čitelný a přímočarý kód před skrytou „magií“ frameworků.
- Jasně odděluj doménové hranice; vazby mezi oblastmi řeš vědomě a čitelně (ne tichým přepisováním cizích pravidel).
- Neměň veřejná API, sdílené datové kontrakty ani pravidla vazeb bez předchozího zachycení ve specifikacích a plánu.
- Při opravě chyby nejprve vytvoř nebo uprav test, který chybu reprodukuje, a teprve poté ji oprav.