# Specifikace entit: případy a komunikace

Tento dokument navrhuje doménové entity pro případy a zprávy. Jde o logický návrh, ne o hotové databázové schéma. Neurčuje nevyřešené přechody workflow ani databázové typy, indexy a technické detaily úložiště.

## Case (Případ)

Reprezentuje jednu související věc vyřizovanou podatelnou.

Navržené údaje:

- identifikátor;
- aktuální stav: nový, otevřený, řešený nebo vyřízený;
- aktuální odbor, nepovinný;
- neměnný kanál podatelny určený pro komunikaci s protistranou;
- komunikační protistrana nebo odkaz na ni, pokud je známa;
- čas založení a poslední změny.

Případ má více zpráv a více záznamů historie akcí. Aktuální odbor je uložen na případu; samostatná entita historie zařazení se nenavrhuje. Historie změn odboru se zobrazuje z událostí případu. Případ ve stavu „nový“ nebo „otevřený“ lze předat jinému odboru nebo vrátit do společné fronty bez odboru. Změna odboru nemění kanál případu. Oprávnění a postup předání jsou popsány v organizační specifikaci.

Případ vzniká až po rozhodnutí operátora, že příchozí zpráva zakládá nový případ; jeho kanálem je kanál této zprávy. Kanál případu je neměnný a určuje kanál pro následnou komunikaci s protistranou, i když její reakce přijde jiným kanálem. Zprávy interní komunikace s referenty mohou používat jiný kanál.

## Message (Zpráva)

Reprezentuje jednu příchozí nebo odchozí zprávu.

Navržené údaje:

- identifikátor a nepovinná vazba na případ (nejvýše jeden);
- směr komunikace (příchozí/výstupní), samostatně od kanálu;
- skutečně použitý kanál podatelny (například konkrétní e-mailová adresa či datová schránka), samostatně od kanálu případu;
- stav zprávy, jehož povolené hodnoty závisejí na směru: příchozí zpráva může být „nová“, „odmítnutá“ nebo „akceptovaná“, výstupní „k odeslání“, „odeslaná“ nebo „mrtvá“;
- počet opakovaných pokusů o odeslání u výstupní zprávy;
- odesílatel, příjemci, předmět a časy přijetí či odeslání;
- komunikační protistrana nebo odkaz na ni, pokud je známa;
- obsah zprávy s možností odlišit textovou a HTML podobu;
- identifikátor zprávy v externím systému, pokud existuje.

Zpráva může mít více příloh. Její vazba na případ je nepovinná: příchozí zpráva ve stavu „nová“ čeká na zpracování a nemá případ; odmítnutá zpráva je rovněž bez případu. Operátor může novou zprávu zařadit jako nový případ nebo ji ručně připojit k existujícímu případu; v obou případech ji označí jako „akceptovanou“. Akceptovaná příchozí zpráva musí mít vazbu na právě jeden případ. Předání referentovi vytváří výstupní zprávu navázanou na případ a na cílového referenta; zpráva se zařadí do fronty „k odeslání“ a případ přejde do stavu „řešený“. Interní komunikace s referentem může používat samostatný kanál, aniž by se změnil kanál případu pro protistranu. Příchozí reakce protistrany může být připojena k existujícímu případu, čímž se vyřízený případ znovu otevře. Stav zprávy nemění logický stav případu.

Plánovaný proces omezeně opakuje neúspěšné odeslání podle konfigurovaného maxima; počet opakování se ukládá u zprávy. Po vyčerpání limitu se zpráva označí jako „mrtvá“, zůstává uložena a další automatické odesílání se zastaví. Ruční opětovné zařazení mrtvé zprávy zatím není podporováno.

Automatické párování využívá identifikátory podle kanálu. E-mail může použít hlavičky jako `Message-ID` a `In-Reply-To` nebo identifikátor v předmětu či těle odpovědi; datová zpráva může využít jednací číslo v metadatech. Identifikátor vložený do předmětu či těla se při zpracování nesmí odstranit. Automatické párování nemusí vždy uspět; operátor může zprávu přiřadit ručně. Pokud se zpráva nepodaří spárovat automaticky, zůstává bez případu do rozhodnutí operátora.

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
- nepovinná přímá vazba na související zprávu;
- volitelná doplňující data jako JSON řetězec;

Události se zobrazují v UI v časové posloupnosti a mohou odkazovat na související zprávy. Cílem je zobrazit historii akcí; obnova libovolného dřívějšího stavu z událostí není požadována. U události změny odboru doplňující JSON obsahuje identifikátor původního a nového odboru; hodnota `null` může označovat nezařazený stav. Konkrétní názvy klíčů a schéma JSON se stanoví později.

## CommunicationParty (Komunikační protistrana)

Evidence externích subjektů, které někdy komunikovaly s podatelnou. Identifikátorem je e-mailová adresa nebo ID datové schránky. Slučování více adres či schránek pod společnou osobu nebo organizaci není v současném rozsahu. Zpráva a případ mohou na subjekt odkazovat; tím lze zobrazit případy podle tohoto identifikátoru. Záznam lze založit například z hlavičky `From` příchozího e-mailu, včetně zpráv, které ještě nemají případ.

## Channel (Kanál podatelny)

Reprezentuje konkrétní komunikační endpoint podatelny. Jedna podatelna může mít více kanálů stejného typu.

Navržené údaje: identifikátor, typ (například e-mail nebo datová schránka), adresa či externí ID, příznak aktivního kanálu, případný výchozí odbor pro automatické zařazení nového případu, parametry endpointu a přístupová tajemství. Jeden kanál může být určen pro komunikaci s protistranami; vyhrazený kanál může sloužit pro interní e-mailovou komunikaci s referenty.

`parameters` je textové pole obsahující JSON objekt s netajnými parametry konkrétního endpointu; jeho struktura se validuje podle typu kanálu. `secrets` je oddělené textové pole obsahující JSON objekt s tajnými hodnotami, uložený ve formátu `<typ_sifry>:<data>`. Podporované typy jsou `plain` pro ladicí účely a `AES-256-GCM` pro šifrování; šifrovaný Base64 payload obsahuje nonce a šifrovaná data s autentizační značkou. Seznam typů lze rozšířit. Aktivní metoda se volí v externí konfiguraci `SECRETS_CIPHER` a výchozí metodou je `AES-256-GCM`. Klíč AES je dodán jako Base64 reprezentace 32 náhodných bajtů přes externí konfiguraci `SECRETS_KEY`, nikoli uložen v databázi.

Při založení kanálu je `parameters` prázdný JSON objekt a `secrets` neobsahuje žádné tajné hodnoty. Běžné CRUD API může číst a měnit `parameters`, nikdy však nevrací ani nepřijímá `secrets`. Tajemství lze nastavit samostatným API; přijme JSON objekt v otevřené podobě, celý objekt nahradí a uloží jej metodou zvolenou v `SECRETS_CIPHER`. Odpověď neobsahuje tajné hodnoty. Plánovače načítají nastavení konkrétního endpointu z kanálu. Globální nastavení aplikace, například intervaly plánovaných úloh a limit opakování, zůstávají v konfiguraci aplikace.

`SECRETS_KEY` je určeno pro obnovitelná tajemství integračních účtů. Přihlašovací hesla operátorů se ukládají pouze jako jednosměrné hashe v autentizační vrstvě a do `Channel.secrets` nepatří.

Případ odkazuje na jeden neměnný kanál pro komunikaci s protistranou. Zpráva zaznamenává skutečně použitý kanál, který se může lišit od kanálu případu, zejména u interní komunikace s referentem nebo příchozí reakce doručené jiným kanálem. Odpověď protistraně se odešle přes kanál případu. Změna odboru případu kanál nemění.

## Vztahy

- jeden případ má více zpráv;
- jedna zpráva patří nejvýše k jednomu případu; nová nebo odmítnutá příchozí zpráva případ nemá a akceptovaná příchozí zpráva má právě jeden případ;
- jedna zpráva může mít více příloh;
- jeden případ má více událostí, ze kterých lze rekonstruovat historii zařazení;
- případ nebo zpráva odkazují na komunikační protistranu;
- případ odkazuje na neměnný kanál pro komunikaci s protistranou;
- zpráva odkazuje na skutečně použitý kanál a zpráva předaná referentovi může odkazovat na cílového referenta z organizační specifikace;
- kanál může mít výchozí odbor, který se použije při automatickém zařazení případu; pozdější změna odboru kanál neovlivní.
