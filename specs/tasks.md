# Implementační úkoly: základ domén a komunikační procesy

Plán schválen uživatelem. První implementační průchod je hotový; nezaškrtnuté body zůstávají otevřené.

## 1. Persistence a databázové schéma

- [x] Doplnit Spring Data JPA, Bean Validation a Flyway podle schváleného technického plánu.
- [x] Vytvořit první migraci pro organizační entity: odbory, operátory, přiřazení, referenty a kanály.
- [x] Vytvořit migrační tabulky pro případy, zprávy, události, protistrany a metadata příloh včetně FK a stavových omezení.
- [x] Přidat unikátní omezení pro externí ID zprávy v rámci kanálu a indexy pro list/detail dotazy.
- [ ] Ověřit migrace a referenční integritu na PostgreSQL 16 (zatím ověřeno na H2 v režimu PostgreSQL).

## 2. Doménové entity a repositories

- [x] Implementovat entity a enumy pro odbory, operátory, přiřazení, referenty a kanály včetně příznaků platnosti.
- [x] Implementovat entity a enumy pro případy, zprávy, události, komunikační protistrany a metadata příloh.
- [x] Vynutit vazbu akceptované příchozí zprávy na případ a nepřítomnost případu u nové/odmítnuté zprávy.
- [x] Zachovat neměnnost kanálu případu při změně odboru.
- [x] Implementovat repositories včetně filtrovaných list/detail dotazů, lookupu protistrany a idempotentního lookupu externích zpráv.

## 3. Servisní vrstva a organizační CRUD

- [x] Implementovat validační služby a CRUD pro odbory, operátory, přiřazení, referenty a kanály.
- [x] Implementovat `DELETE` jako zneplatnění; fyzické mazání propojených záznamů zakázat.
- [x] Implementovat read-only query služby pro případy a zprávy.
- [ ] Implementovat převod přijatých e-mailů a ISDS zpráv do doménového modelu bez automatického založení případu (e-mail hotov, ISDS čeká na SOAP klienta).
- [x] Implementovat uložení komunikační protistrany podle e-mailové adresy nebo ID datové schránky bez slučování různých identifikátorů.
- [x] Implementovat evidenci výsledku odesílání, čítače opakování a přechod do stavu `dead` po dosažení konfigurovaného maxima.

## 4. REST API

- [x] Vytvořit explicitní Spring MVC CRUD kontrolery a DTO pro odbory, operátory, přiřazení, referenty a kanály.
- [x] Zajistit, aby `DELETE` endpointy organizačních záznamů pouze zneplatňovaly záznam.
- [x] Vytvořit read-only list/detail endpointy pro případy a zprávy.
- [x] Vrátit konzistentní odpovědi pro neexistující záznamy a nevalidní vstupy; databázové konflikty referenční integrity vyžadují doplnit.
- [x] Ověřit v implementaci, že kontrolery neposkytují mutační API pro případy/zprávy a volají servisní vrstvu.

## 5. E-mailové adaptéry a plánované procesy

- [x] Definovat externí konfiguraci intervalů, limitů, serverů a přístupových údajů; pro produkční `max-retries` vyžadovat explicitní hodnotu.
- [x] Přidat e-mailový adaptér pro příjem přes IMAP a odesílání přes SMTP.
- [x] Implementovat konfigurovatelný plánovaný příjem pro aktivní e-mailové kanály.
- [x] Parsovat hlavičky, zachovat identifikátory odpovědí včetně předmětu/těla a idempotentně ukládat přijaté zprávy.
- [x] Implementovat plánované odesílání výstupní fronty přes příslušný SMTP kanál.
- [x] Při úspěšném odeslání označit zprávu jako `sent`; při neúspěchu řídit omezené opakování a stav `dead`.

## 6. ISDS SOAP adaptér a plánované procesy

- [x] Ověřit JAVA_ISDS: artefakt je dostupný, licence BSD-3-Clause; starý JAX-WS POM je neplatný a závislosti zastaralé, proto knihovnu nepoužít.
- [ ] Podle výsledku ověření implementovat `IsdsGateway` přes JAVA_ISDS nebo klienta generovaného z oficiálních WSDL.
- [ ] Implementovat plánované načítání seznamu došlých zpráv a stažení nových zpráv pro aktivní ISDS kanály.
- [ ] Mapovat ID datové schránky, jednací číslo, obsah a přílohy do zprávy/protistrany bez automatického založení případu.
- [ ] Implementovat plánované odesílání fronty přes ISDS SOAP a ukládání externího ID po úspěchu.
- [ ] Zajistit idempotentní příjem a omezené opakování odesílání pro ISDS.

## 7. Ověření

- [x] Doplnit jednotkové testy servisních pravidel příjmu a stavů opakovaného odesílání.
- [ ] Doplnit API testy organizačního CRUD a read-only list/detail případů a zpráv.
- [ ] Doplnit testy schedulerů s falešnými IMAP/SMTP/ISDS adaptéry včetně duplicitního příjmu a vyčerpání retry limitu.
- [x] Ověřit, že testy neposílají zprávy do produkčních systémů.
- [x] Spustit `./mvnw test` a `./mvnw package`.
