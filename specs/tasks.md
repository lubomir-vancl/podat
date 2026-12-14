# Implementační úkoly: základ domén a komunikační procesy

Úkoly jsou návrh závislý na schválení `specs/plan.md`. Zdrojový kód se neupravuje, dokud uživatel plán výslovně neschválí.

## 1. Persistence a databázové schéma

- [ ] Doplnit Spring Data JPA, Bean Validation a Flyway podle schváleného technického plánu.
- [ ] Vytvořit první migraci pro organizační entity: odbory, operátory, přiřazení, referenty a kanály.
- [ ] Vytvořit migrační tabulky pro případy, zprávy, události, protistrany a metadata příloh včetně FK a stavových omezení.
- [ ] Přidat unikátní omezení pro externí ID zprávy v rámci kanálu a indexy pro list/detail dotazy.
- [ ] Ověřit migrace a referenční integritu na PostgreSQL 16.

## 2. Doménové entity a repositories

- [ ] Implementovat entity a enumy pro odbory, operátory, přiřazení, referenty a kanály včetně příznaků platnosti.
- [ ] Implementovat entity a enumy pro případy, zprávy, události, komunikační protistrany a metadata příloh.
- [ ] Vynutit vazbu akceptované příchozí zprávy na případ a nepřítomnost případu u nové/odmítnuté zprávy.
- [ ] Zachovat neměnnost kanálu případu při změně odboru.
- [ ] Implementovat repositories včetně filtrovaných list/detail dotazů, lookupu protistrany a idempotentního lookupu externích zpráv.

## 3. Servisní vrstva a organizační CRUD

- [ ] Implementovat validační služby a CRUD pro odbory, operátory, přiřazení, referenty a kanály.
- [ ] Implementovat `DELETE` jako zneplatnění; fyzické mazání propojených záznamů zakázat.
- [ ] Implementovat read-only query služby pro případy a zprávy.
- [ ] Implementovat převod přijatých e-mailů/ISDS zpráv do doménového modelu bez automatického založení případu.
- [ ] Implementovat uložení komunikační protistrany podle e-mailové adresy nebo ID datové schránky bez slučování různých identifikátorů.
- [ ] Implementovat evidenci výsledku odesílání, čítače opakování a přechod do stavu `dead` po dosažení konfigurovaného maxima.

## 4. REST API

- [ ] Vytvořit explicitní Spring MVC CRUD kontrolery a DTO pro odbory, operátory, přiřazení, referenty a kanály.
- [ ] Zajistit, aby `DELETE` endpointy organizačních záznamů pouze zneplatňovaly záznam.
- [ ] Vytvořit read-only list/detail endpointy pro případy a zprávy.
- [ ] Vrátit konzistentní odpovědi pro neexistující záznamy, nevalidní vstupy a porušení referenční integrity.
- [ ] Ověřit, že kontrolery neposkytují mutační API pro případy/zprávy ani obcházení servisních validací.

## 5. E-mailové adaptéry a plánované procesy

- [ ] Definovat externí konfiguraci intervalů, limitů, serverů a přístupových údajů; pro produkční `max-retries` vyžadovat explicitní hodnotu.
- [ ] Přidat e-mailový adaptér pro příjem přes IMAP a odesílání přes SMTP.
- [ ] Implementovat konfigurovatelný plánovaný příjem pro aktivní e-mailové kanály.
- [ ] Parsovat hlavičky, zachovat identifikátory odpovědí včetně předmětu/těla a idempotentně ukládat přijaté zprávy.
- [ ] Implementovat plánované odesílání výstupní fronty přes příslušný SMTP kanál.
- [ ] Při úspěšném odeslání označit zprávu jako `sent`; při neúspěchu řídit omezené opakování a stav `dead`.

## 6. ISDS SOAP adaptér a plánované procesy

- [ ] Ověřit JAVA_ISDS: dostupnost Maven artefaktu, licenci, Java 17 a podporu aktuálních ISDS WSDL; zaznamenat výsledek rozhodnutí.
- [ ] Podle výsledku ověření implementovat `IsdsGateway` přes JAVA_ISDS nebo klienta generovaného z oficiálních WSDL.
- [ ] Implementovat plánované načítání seznamu došlých zpráv a stažení nových zpráv pro aktivní ISDS kanály.
- [ ] Mapovat ID datové schránky, jednací číslo, obsah a přílohy do zprávy/protistrany bez automatického založení případu.
- [ ] Implementovat plánované odesílání fronty přes ISDS SOAP a ukládání externího ID po úspěchu.
- [ ] Zajistit idempotentní příjem a omezené opakování odesílání pro ISDS.

## 7. Ověření

- [ ] Doplnit jednotkové testy servisních pravidel, zneplatnění, vazeb a stavových omezení.
- [ ] Doplnit API testy organizačního CRUD a read-only list/detail případů a zpráv.
- [ ] Doplnit testy schedulerů s falešnými IMAP/SMTP/ISDS adaptéry včetně duplicitního příjmu a vyčerpání retry limitu.
- [ ] Ověřit, že testy neposílají zprávy do produkčních systémů.
- [ ] Spustit `./mvnw test` a `./mvnw package`.
