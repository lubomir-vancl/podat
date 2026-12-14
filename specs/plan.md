# Technický plán: základ datových oblastí a komunikační procesy

**Stav:** schváleno uživatelem; implementace probíhá.

## Cíl a rozsah

Připravit persistence, servisní vrstvu a základní REST API pro dohodnuté entity podatelny. Organizační a konfigurační entity budou mít CRUD, přičemž `DELETE` znamená zneplatnění bez fyzického odstranění. Případy a zprávy budou mít pouze čtecí endpointy pro seznam a detail. Příjem a odesílání e-mailů i datových zpráv poběží v plánovaných procesech.

Plán je první základ, který se bude rozšiřovat o konkrétní use case. Autorizace, interaktivní workflow operátora, UI a ruční opětovné zařazení mrtvé zprávy nejsou součástí tohoto rozsahu.

## Primárně měněná oblast

Backendové doménové a aplikační vrstvy podatelny:

- JPA entity, databázové vazby, omezení a migrace;
- Spring Data repositories;
- aplikační služby a validační pravidla;
- REST kontrolery, DTO a mapování chyb;
- plánované procesy pro příjem a odesílání zpráv přes e-mail a ISDS SOAP.

## Dotčené oblasti a závislosti

| Oblast | Dopad |
|---|---|
| Organizace a přístupy | Vlastní datový model a CRUD logika pro odbory, operátory, přiřazení, referenty a kanály. Zneplatnění zachová vazby. Autorizace se zatím nevynucuje. |
| Případy a zprávy | Vlastní datový model, read-only API pro seznam/detail případů a zpráv, persistence událostí a stavů; zprávy vytvářejí či mění také integrační služby. |
| Komunikační protistrany a přílohy | Evidence protistran se zakládá z přijatých zpráv; metadata příloh se ukládají, samotné binární úložiště zůstává mimo tento plán. |
| E-mail a ISDS | Nová integrační a scheduler vrstva. E-mail přes IMAP/SMTP; datové zprávy přímo přes ISDS SOAP. Přihlašovací údaje budou mimo doménové tabulky, v externí konfiguraci/secret store. |
| Autentizace a autorizace | Bez změny v této fázi; kontrolery jsou určeny jen pro testovací/nevystavené prostředí. Před nasazením veřejně dostupného API musí následovat samostatný plán autorizace. |

## Návrh technické struktury

Projekt používá Java 17, Spring Boot 4.2, Spring Web, Maven a PostgreSQL 16. Persistence a migrace zatím v projektu nejsou. Navrhuji doplnit Spring Data JPA/Hibernate, Bean Validation a Flyway. Pro správu entit navrhuji explicitní Spring MVC kontrolery a DTO místo automatického vystavení Spring Data REST; servisní vrstva tak zůstane jediným místem pro validaci, zneplatnění a budoucí autorizaci.

Navržené balíčky podle vrstev a domén:

- `domain`: entity a enumy;
- `repository`: persistence rozhraní;
- `service`: CRUD, dotazy, příjem, odesílání a pravidla stavů;
- `web`: kontrolery, request/response DTO a mapování chyb;
- `integration.email` a `integration.isds`: adaptéry protokolů;
- `scheduler`: oddělené úlohy pro příjem a odesílání.

Konkrétní databázové typy, názvy tabulek a migrace se stanoví v implementaci podle schváleného modelu. Doporučené technické volby k potvrzení: UUID identifikátory, časové údaje v UTC, relační FK s omezením fyzického mazání a unikátní klíč externí zprávy v rámci kanálu pro idempotentní příjem.

## Datový model a hranice API

### Organizační a konfigurační CRUD

- `Department`, `Operator`, `OperatorDepartmentMembership`, `Referent`, `Channel`;
- kolekce CRUD endpointů pod `/api/departments`, `/api/operators`, `/api/memberships`, `/api/referents` a `/api/channels`;
- operace `DELETE` nastaví záznam jako neaktivní/neplatný a ponechá historické FK;
- `Channel` bude možné konfigurovat pro e-mail nebo datovou schránku, pro vnější komunikaci nebo interní komunikaci s referentem, včetně výchozího odboru;
- kanály, odbory, operátoři a referenti se při deaktivaci fyzicky nemažou.

### Případy a komunikace

- entity `Case`, `Message`, `Attachment` (metadata), `CaseEvent` a `CommunicationParty`;
- read-only endpointy `GET /api/cases`, `GET /api/cases/{id}`, `GET /api/messages` a `GET /api/messages/{id}`;
- případ odkazuje na neměnný vnější kanál; zpráva eviduje skutečně použitý kanál;
- zpráva má stav omezený směrem. Příchozí zprávy: `new`, `rejected`, `accepted`; odchozí: `queued`, `sent`, `dead`;
- akceptovaná příchozí zpráva vyžaduje vazbu na jeden případ; nová a odmítnutá zpráva ji nemají;
- odchozí zpráva eviduje čítač opakovaných pokusů. Po konfigurovaném maximu přejde do stavu `dead`, zůstane v databázi a scheduler ji dále nevybírá;
- read-only API zatím neposkytne ruční klasifikaci zprávy, vytváření/předávání případů, změnu odboru ani opětovné zařazení mrtvé zprávy. Tyto operace se přidají jako samostatné use case.

### Plánované e-mailové procesy

- příjem přes konfigurované IMAP schránky; každá přijatá zpráva se uloží jako nová, bez automatického založení případu;
- odesílání přes SMTP podle výstupního kanálu a fronty zpráv;
- převod hlaviček, předmětu, těla a identifikátorů na `Message`, přiřazení `CommunicationParty` podle adresy `From`;
- idempotentní import podle externího ID a kanálu;
- úspěšné odeslání přepne zprávu na `sent`; neúspěchy se omezeně opakují a po vyčerpání maxima označí jako `dead`;
- četnost běhu, timeouty, limity a přístupové údaje budou konfigurovatelné mimo databázová hesla aplikace;
- maximum opakování bude povinná konfigurace bez implicitního produkčního defaultu; testovací profil nastaví explicitní hodnotu.

### Plánované ISDS SOAP procesy

- příjem: plánovaně načíst seznam došlých zpráv, stáhnout dosud neevidované zprávy a uložit je jako nové zprávy bez automatického založení případu;
- odesílání: plánovaně zpracovat výstupní zprávy čekající na odeslání, uložit externí identifikátor po úspěšném přijetí ISDS a použít omezené opakování;
- mapovat ID datové schránky, jednací číslo, obálku, obsah, přílohy a dostupné doručovací informace do doménového modelu;
- ověřit kandidáta [JAVA_ISDS](https://github.com/xrosecky/JAVA_ISDS): artefakt `cz.abclinuxu.datoveschranky:isds:1.0.0.Alpha` se z Maven repozitáře stáhne, ale jeho starý JAX-WS 2.2.10 POM je neplatný (`tools.jar` musí být absolutní cesta) a přináší zastaralé závislosti; knihovnu proto nepoužívat;
- ISDS implementovat za `IsdsGateway` portem klientem generovaným z oficiálních WSDL pomocí podporovaného SOAP stacku. ISDS popisuje služby CreateMessage a MessageDownload v [Provozním řádu ISDS](https://info.mojedatovaschranka.cz/info/files/2167_Provozni_rad_ISDS.pdf#page=18); seznamy a oficiální technické podklady jsou v [dokumentaci ISDS](https://datovka.gov.cz/info/cs/).

## Migrace a integritní pravidla

- přidat migrace pro všechny schválené tabulky a FK;
- zachovat existující historické vazby; fyzické mazání organizačních a konfiguračních záznamů zakázat;
- přidat kontrolu kombinace směru a stavu zprávy a konzistenci `case_id` pro příchozí stavy;
- zajistit jedinečnost identifikátoru zprávy v rámci kanálu, pokud jej externí systém poskytuje;
- čítač opakování držet na `Message`; nepoužívat počet událostí jako odvozenou hodnotu;
- dbát na neměnnost `Case.channel_id` a zapisovat změny stavu/přiřazení do `CaseEvent`.

## Rizika a otevřené body

- JAVA_ISDS byla ověřena jako dostupná, ale kvůli neplatnému starému JAX-WS POM a zastaralým závislostem byla vyřazena; použití generovaného klienta z oficiálních WSDL je implementační požadavek.
- Technické významy potvrzení a doručení se mezi SMTP a ISDS liší. První rozsah označí zprávu jako odeslanou po úspěšném přijetí protokolem; doručenky a další stavové události budou následným use case.
- Limit opakování bude povinná externí konfigurace bez implicitního produkčního defaultu; jeho konkrétní hodnota se stanoví v nasazovacím prostředí.
- Nejednoznačný výsledek po síťovém timeoutu může vést k duplicitnímu odeslání. Adaptery musí podle možností ověřit stav přes externí ID; garantované exactly-once doručení není součástí plánu.
- Specifikace dosud neurčuje dobu uchování odmítnutých zpráv; čisticí scheduler proto není součástí tohoto plánu.
- Binární úložiště příloh, autentizace, oprávnění, přesné filtrování/paginace a provoz více instancí scheduleru se dopracují samostatně.
- V této fázi nebudou API endpointy veřejně zabezpečené; běží pouze v testovacím prostředí.

## Ověření a Definition of Done

- migrační schéma odpovídá vazbám a zákazům fyzického mazání;
- servisní testy pokrývají CRUD/zneplatnění, vazby a pravidla stavů;
- API testy ověřují organizační CRUD a read-only přístup k případům/zprávám;
- integrační testy používají testovací adaptéry; žádný test neposílá zprávu do produkčního SMTP/ISDS;
- scheduler testy ověřují idempotentní import, omezené opakování a přechod do `dead`;
- `./mvnw test` a `./mvnw package` projdou před dokončením implementace.
