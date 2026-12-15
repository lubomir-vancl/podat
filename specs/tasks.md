# Implementační úkoly: základ domén a komunikační procesy

Základní plán a doplnění konfigurace kanálů byly schváleny. Nezaškrtnuté body zůstávají otevřené.

## 1. Persistence a databázové schéma

- [x] Doplnit Spring Data JPA, Bean Validation a Flyway podle schváleného technického plánu.
- [x] Vytvořit první migraci pro organizační entity: odbory, operátory, přiřazení, referenty a kanály.
- [x] Vytvořit migrační tabulky pro případy, zprávy, události, protistrany a metadata příloh včetně FK a stavových omezení.
- [x] Přidat unikátní omezení pro externí ID zprávy v rámci kanálu a indexy pro list/detail dotazy.
- [ ] Ověřit migrace a referenční integritu na PostgreSQL 16 (zatím ověřeno na H2 v režimu PostgreSQL).
- [x] Rozšířit `Channel` o prázdná pole `parameters` a `secrets`; ověřit, že Hibernate `ddl-auto=update` přidá sloupce.
- [ ] Při případném generování DDL nastavit výstup mimo adresář migrací nebo sladit název/verzi s existující `V1__create_podat_schema.sql`.

## 2. Doménové entity a repositories

- [x] Implementovat entity a enumy pro odbory, operátory, přiřazení, referenty a kanály včetně příznaků platnosti.
- [x] Implementovat entity a enumy pro případy, zprávy, události, komunikační protistrany a metadata příloh.
- [x] Vynutit vazbu akceptované příchozí zprávy na případ a nepřítomnost případu u nové/odmítnuté zprávy.
- [x] Zachovat neměnnost kanálu případu při změně odboru.
- [x] Implementovat repositories včetně filtrovaných list/detail dotazů, lookupu protistrany a idempotentního lookupu externích zpráv.
- [x] Rozšířit `Channel` o JSON text `parameters` a prefixed JSON `secrets`; validovat strukturu parametrů podle typu kanálu.

## 3. Servisní vrstva a organizační CRUD

- [x] Implementovat validační služby a CRUD pro odbory, operátory, přiřazení, referenty a kanály.
- [x] Implementovat `DELETE` jako zneplatnění; fyzické mazání propojených záznamů zakázat.
- [x] Přesunout e-mailové nastavení endpointu z `MessagingProperties` do `Channel` a odebrat per-channel account mapu; globální scheduler a retry nastavení ponechat v konfiguraci aplikace.
- [ ] Při implementaci ISDS adaptéru načítat nastavení datové schránky z `Channel` (adaptér zatím není implementován).
- [x] Implementovat čtení a zápis aktivní metody `SECRETS_CIPHER` (výchozí `AES-256-GCM`; `plain` jen explicitně pro ladění) s klíčem `SECRETS_KEY` z externí konfigurace; rozhraní umožní doplnit další šifrovací typy.
- [x] Implementovat read-only query služby pro případy a zprávy.
- [ ] Implementovat převod přijatých e-mailů a ISDS zpráv do doménového modelu bez automatického založení případu (e-mail hotov, ISDS čeká na SOAP klienta).
- [x] Implementovat uložení komunikační protistrany podle e-mailové adresy nebo ID datové schránky bez slučování různých identifikátorů.
- [x] Implementovat evidenci výsledku odesílání, čítače opakování a přechod do stavu `dead` po dosažení konfigurovaného maxima.

## 4. REST API

- [x] Vytvořit explicitní Spring MVC CRUD kontrolery a DTO pro odbory, operátory, přiřazení, referenty a kanály.
- [x] Zahrnout `parameters` do Channel CRUD; nevystavovat `secrets` v běžných request/response DTO.
- [x] Přidat `PUT /api/channels/{id}/secrets`, který přijme plaintext JSON, atomicky nahradí tajemství kanálu, aktivní metodou jej zašifruje a vrátí `204` bez jejich hodnot.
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
- [x] Otestovat, že Channel CRUD nikdy nevrátí tajemství, jejich update je úplná náhrada a šifrovací formáty lze rozšířit.
- [x] Ověřit, že Spring Data REST automaticky neexportuje žádné repository a neobchází explicitní API.
- [ ] Ověřit generované DDL a zdokumentovat, že vývojový `ddl-auto=update` se nepoužívá jako produkční migrační strategie.
- [x] Ověřit, že testy neposílají zprávy do produkčních systémů.
- [x] Spustit `./mvnw test` a `./mvnw package`.
