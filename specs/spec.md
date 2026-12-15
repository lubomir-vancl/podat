# Podatelna

Systém organizuje komunikaci úřadu s občany a dalšími subjekty. Příchozí zprávy se evidují; operátor rozhoduje, zda z nich založí nový případ, připojí je k existujícímu případu, nebo je odmítne. Ze systému lze odesílat odpovědi. Související komunikace a její historie se sdružují do případu.

První verze podporuje e-mail. Model kanálů má být rozšiřitelný o datové schránky, spisový systém, jiné integrační endpointy a webový formulář. Workflow případu má být nezávislé na použitém kanálu.

## Pojmy a role

### Úřad
Subjekt, který vlastní podatelnu a odpovídá za vyřizování zpráv.

### Komunikační protistrana
Osoba, organizace nebo systém mimo podatelnu, se kterým úřad komunikuje. Občan je jedním z možných typů protistrany.

### Zpráva
Jednotka komunikačního toku. Směr zprávy je samostatný údaj: příchozí nebo výstupní. Kanál (například e-mail nebo webový formulář) je další samostatný údaj. Zpráva může obsahovat metadata, například předmět, tělo v textové či HTML podobě a přílohy. Do budoucna může obsahovat i strukturovaný nebo proprietární obsah.

Zpráva má společný údaj stavu, jehož povolené hodnoty závisejí na směru. Příchozí zpráva může být „nová“, „odmítnutá“ nebo „akceptovaná“; nová čeká na rozhodnutí operátora, akceptovaná je přiřazena k případu a odmítnutá případ nemá. Výstupní zpráva může být „k odeslání“, „odeslaná“ nebo „mrtvá“. Tyto stavy zprávy jsou oddělené od logického stavu případu. Konkrétní potvrzení a výsledky přenosu se mohou lišit podle kanálu a zůstávají otevřené. Odeslání výstupní zprávy samo o sobě nemění logický stav případu.

Plánovaný proces odesílání omezeně opakuje neúspěšné pokusy podle konfigurovaného maxima. Po vyčerpání limitu se zpráva označí jako „mrtvá“, zůstává uložena v databázi a proces ji dále automaticky neodesílá. Počet opakování se eviduje přímo u zprávy. Ruční opětovné zařazení mrtvé zprávy zatím není součástí workflow.

Příchozí zpráva sama o sobě automaticky nezakládá případ. Ve stavu „nová“ čeká na rozhodnutí operátora, který ji buď zařadí jako nový případ, přiřadí k existujícímu případu a označí jako „akceptovanou“, nebo ji označí jako „odmítnutou“. Odmítnuté zprávy jsou určeny pro zbytečná podání a spam.

### Kanál podatelny

Kanál je konkrétní komunikační endpoint podatelny, například e-mailová adresa nebo datová schránka. Jedna podatelna může mít více kanálů stejného typu. Kanál obsahuje vlastní netajné JSON `parameters` pro konfiguraci endpointu a oddělené `secrets` s přístupovými tajemstvími. Konfigurace konkrétního kanálu je editovatelná v UI. Kanál může mít nastavený výchozí odbor pro automatické zařazení případu; následná změna odboru kanál případu nemění.

Běžné CRUD API tajemství nevrací ani nepřijímá. Tajemství lze měnit samostatným API; přijme JSON objekt v otevřené podobě, celý objekt tajemství nahradí, uloží jej aktivní metodou z konfigurace a odpověď hodnoty tajemství neobsahuje. Ukládají se jako `<typ_sifry>:<data>`: `plain:<JSON>` je dovoleno pouze při výslovném ladicím nastavení, `AES-256-GCM:<Base64>` je výchozí šifrovaná metoda. Šifrovaný payload obsahuje nonce a autentizovaná šifrovaná data. Aktivní metoda je v `SECRETS_CIPHER`; `SECRETS_KEY` je Base64 reprezentace 32 náhodných bajtů dodaná mimo databázi v externí konfiguraci. Tento mechanismus je určen pro obnovitelná tajemství; přihlašovací hesla operátorů se budou pouze jednosměrně hashovat.

Nastavení endpointu, například IMAP/SMTP nebo přístup k ISDS, patří do konkrétního kanálu. Globální parametry aplikace, zejména intervaly plánovačů a limit opakování odesílání, zůstávají v konfiguraci aplikace.

Případ má neměnný kanál pro komunikaci s protistranou. Veškerá následná komunikace s protistranou, včetně odpovědi na reakci doručenou jiným kanálem, probíhá přes kanál případu. Jednotlivá zpráva zároveň eviduje kanál, přes který byla skutečně přijata nebo odeslána. Interní e-mailová komunikace s referenty může používat samostatný vyhrazený kanál; zprávy referentům ani jejich odpovědi nemění kanál případu pro komunikaci s protistranou.

Webový formulář je budoucí možný vstupní kanál. Formulář vyžaduje e-mailovou adresu pro odpověď. Po přijetí podání může systém vytvořit krátké automatické potvrzení jako samostatnou výstupní e-mailovou zprávu. Zda bude toto potvrzení povinné, nebo volitelné, zatím není rozhodnuto. Ověřování zadané e-mailové adresy není součástí aktuální specifikace.

### Případ
Případ sdružuje související příchozí a odchozí zprávy: původní zprávu, zprávy předávané referentům, jejich odpovědi, odpovědi odesílané protistraně a následné reakce. Případ eviduje také časovou posloupnost akcí, které se ho týkají, a odkaz na komunikační protistranu a neměnný kanál pro komunikaci s touto protistranou.

Případ vznikne až rozhodnutím operátora, který příchozí zprávu zařadí jako nový případ. Další související zprávy lze připojit k případu. E-mailové hlavičky (například `Message-ID` a `In-Reply-To`), identifikátor zachovaný v předmětu či těle odpovědi nebo jednací číslo v metadatech datové zprávy mohou pomoci určit souvislost. Automatické párování nemusí být vždy úspěšné; operátor může zprávu k případu přiřadit ručně. Identifikátor vložený do předmětu či těla odpovědi se při zpracování zachovává. Příchozí reakce na vyřízený případ jej znovu otevře.

#### Stavy případu

- **nový** – operátor zařadil příchozí zprávu jako nový případ a dosud nerozhodl o jeho dalším vyřízení. Zařazení pod odbor samo o sobě stav nemění.
- **otevřený** – případ čeká na další rozhodnutí operátora, například po vrácení od referenta nebo po nové reakci na vyřízený případ.
- **řešený** – případ byl předán referentovi a čeká se na jeho reakci.
- **vyřízený** – případ byl vyřízen. Nová související příchozí zpráva jej může znovu otevřít.

Reakce referenta může případ vrátit operátorovi, čímž se případ otevře, nebo jej označit jako vyřízený bez další reakce. Referent obvykle obdrží e-mail s celou zprávou nebo upozornění s odkazem na zvláštní webové rozhraní. Konkrétní způsob předání odpovědi a reakce referenta může být součástí REST API a bude dopracován.

Stav případu popisuje logické vyřizování a nezávisí na technickém stavu výstupní zprávy. Případ tedy může být vyřízený, zatímco odpověď čeká na odeslání; pozdější odeslání nemění stav případu.

| ze stavu | do stavu  | popis akce                    |
|----------|-----------|-------------------------------|
| nový     | vyřízený  | operátor odpověděl            |
| nový     | vyřízený  | operátor ukončil bez odpovědi |
| nový     | řešený    | předán referentovi            |
| řešený   | vyřízený  | referent odpověděl            |
| řešený   | vyřízený  | referent ukončil bez odpovědi |
| řešený   | otevřený  | referent odmítl řešit, vrátil |
| vyřízený | otevřený  | po další reakci občana        |
| otevřený | řešený    | předán referentovi            |
| otevřený | vyřízený  | operátor odpověděl            |
| otevřený | vyřízený  | operátor ukončil bez odpovědi |

```mermaid
stateDiagram-v2
    N : nový
    R : řešený
    O : otevřený
    V : vyřízený
    N --> V : ukončeno
    N --> V : odpověď
    N --> R : předáno
    R --> V : ukončeno
    R --> V : odpověď
    R --> O : vráceno
    V --> O : reakce
    O --> V : ukončeno
    O --> V : odpověď
    O --> R : předáno
```

### Odbor
Organizační část úřadu odpovědná za určitou agendu. Případ může být bez odboru nebo zařazen pod jeden odbor. Zařazení pod odbor omezuje viditelnost případů na oprávněné pracovníky tohoto odboru.

Předání případu odboru mění jeho zařazení, nevytváří zprávu a samo nemění stav případu ani jeho kanál. Případ ve stavu „nový“ nebo „otevřený“ lze předat jinému odboru přímo z detailu případu. Operátor odboru může vybrat cílový odbor, ale vidí pouze referenty svého odboru a nemůže případ předat referentovi jiného odboru. Případ lze také vrátit do společné fronty bez odboru; tuto akci může provést operátor odboru i hlavní operátor.

Předání referentovi vytvoří výstupní zprávu ve frontě „k odeslání“ a případ přejde do stavu „řešený“. Zpráva může být odeslána přes vyhrazený interní kanál; její odeslání ani odpověď referenta nemění kanál určený pro komunikaci s protistranou.

### Operátor
Pracovník podatelny s přístupem k jejímu UI. Operátor může být přiřazen k více odborům. V rámci jedné session může mít aktivní jeden odbor; operátor bez odborového přiřazení má přístup ke všem případům a může případy zařazovat pod odbory.

### Admin odboru
Uživatel s oprávněním spravovat organizační údaje svého odboru, operátory a seznam referentů. Administrátorská role sama o sobě nezahrnuje oprávnění manipulovat s případy.

### Super admin
Spravuje odbory, přiřazení operátorů k odborům, jejich administrátorské role a nastavení podatelny. Administrátorská role sama o sobě nezahrnuje oprávnění manipulovat s případy.

### Referent
Osoba nebo případně externí systém, kterému se předávají zprávy k vyřízení. Referent může odpovědět, vrátit případ operátorovi nebo neodpovědět a předat výsledek „bez reakce“. Referenti mohou být přiřazeni k odboru.

## Otevřená rozhodnutí

Následující pravidla nejsou v této specifikaci rozhodnuta a nesmí se odvodit z návrhu entit:

1. Jak dlouho se uchovávají odmítnuté zprávy před odstraněním plánovaným čisticím procesem. Případná budoucí AI heuristika pro dřívější odstranění není součástí současného rozsahu.
2. Zda bude automatické potvrzení přijetí podání z webového formuláře povinné, nebo volitelné.
3. Konkrétní technická potvrzení a výsledky přenosu pro jednotlivé kanály a nakonfigurovaná maximální hodnota opakování odeslání.
4. Podrobný postup reakce referenta a cílové REST API či webové rozhraní.

Zprávy, přílohy a historie se v první verzi nemažou s výjimkou odmítnutých zpráv, které lze odstranit plánovaným čisticím procesem po stanovené době. Přesná doba uchovávání je otevřená.
