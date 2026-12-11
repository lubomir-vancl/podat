# Podatelna

Systém organizuje komunikaci úřadu s občany a dalšími subjekty. Příchozí zprávy se evidují a operátor rozhoduje, zda je vyřídí sám, zařadí pod odbor, nebo předá referentovi. Ze systému lze odesílat odpovědi. Související komunikace a její historie se sdružují do případu.

První verze podporuje e-mail. Model kanálů má být rozšiřitelný o datové schránky, spisový systém, jiné integrační endpointy a webový formulář. Workflow případu má být nezávislé na použitém kanálu.

## Pojmy a role

### Úřad
Subjekt, který vlastní podatelnu a odpovídá za vyřizování zpráv.

### Komunikační protistrana
Osoba, organizace nebo systém mimo podatelnu, se kterým úřad komunikuje. Občan je jedním z možných typů protistrany.

### Zpráva
Jednotka komunikačního toku. Směr zprávy je samostatný údaj: příchozí nebo výstupní. Kanál (například e-mail nebo webový formulář) je další samostatný údaj. Zpráva může obsahovat metadata, například předmět, tělo v textové či HTML podobě a přílohy. Do budoucna může obsahovat i strukturovaný nebo proprietární obsah.

Směr a technický stav přenosu se evidují odděleně od logického stavu případu. Příchozí zpráva nemá obecný vícestavový workflow; její zpracování je zachyceno stavem případu a jeho událostmi. Výstupní zpráva může mít technický stav, například „k odeslání“ nebo „odeslaná“. Konkrétní potvrzení a stavy přenosu se mohou lišit podle kanálu. Odeslání výstupní zprávy samo o sobě nemění logický stav případu.

Webový formulář je budoucí možný vstupní kanál. Formulář vyžaduje e-mailovou adresu pro odpověď. Po přijetí podání může systém vytvořit krátké automatické potvrzení jako samostatnou výstupní e-mailovou zprávu. Zda bude toto potvrzení povinné, nebo volitelné, zatím není rozhodnuto. Ověřování zadané e-mailové adresy není součástí aktuální specifikace.

### Případ
Případ sdružuje související příchozí a odchozí zprávy: původní zprávu, zprávy předávané referentům, jejich odpovědi, odpovědi odesílané protistraně a následné reakce. Případ eviduje také log akcí, které se ho týkají.

Prvotní příchozí zpráva zakládá případ. Další související zprávy se evidují pod tímto případem. Způsob, jak systém nebo operátor určí souvislost nové zprávy s existujícím případem, zatím není stanoven. Příchozí reakce na vyřízený případ jej znovu otevře.

#### Stavy případu

- **nový** – případ vznikl z příchozí zprávy a operátor dosud nerozhodl, jak s ním naloží. Zařazení pod odbor samo o sobě stav nemění.
- **otevřený** – případ čeká na další rozhodnutí operátora, například po vrácení od referenta nebo po nové reakci na vyřízený případ.
- **řešený** – případ byl předán referentovi a čeká se na jeho reakci.
- **vyřízený** – případ byl vyřízen. Nová související příchozí zpráva jej může znovu otevřít.
- **odmítnutý** – operátor odmítl nový případ, například jako spam. Odmítnutí případu je možné pouze ve stavu „nový“, před jakoukoli odpovědí.

Reakce referenta může případ vrátit operátorovi, čímž se případ otevře, nebo jej označit jako vyřízený bez další reakce. Konkrétní způsob těchto reakcí není zatím určen; může být součástí REST API.

Stav případu popisuje logické vyřizování a nezávisí na technickém stavu výstupní zprávy. Případ tedy může být vyřízený, zatímco odpověď čeká na odeslání; pozdější odeslání nemění stav případu.

| ze stavu | do stavu  | popis akce                    |
|----------|-----------|-------------------------------|
| nový     | odmítnutý | operátor sám odmítne          |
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
    N --> odmítnutý : spam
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

Předání případu odboru mění jeho zařazení, nevytváří zprávu a samo nemění stav případu. Předání referentovi vytvoří a odešle další zprávu; případ přejde do stavu „řešený“.

### Operátor
Pracovník podatelny s přístupem k jejímu UI. Operátor může být přiřazen k více odborům. V rámci jedné session může mít aktivní jeden odbor; operátor bez odborového přiřazení má přístup ke všem případům a může případy zařazovat pod odbory.

### Admin odboru
Operátor s oprávněním spravovat operátory a seznam referentů svého odboru.

### Super admin
Spravuje odbory, přiřazení operátorů k odborům a jejich roli admina.

### Referent
Osoba nebo případně externí systém, kterému se předávají zprávy k vyřízení. Referent může odpovědět, vrátit případ operátorovi nebo neodpovědět a předat výsledek „bez reakce“. Referenti mohou být přiřazeni k odboru.

## Otevřená rozhodnutí

Následující pravidla nejsou v této specifikaci rozhodnuta a nesmí se odvodit z návrhu entit:

1. Zda lze změnit odbor již otevřeného nebo vyřízeného případu a jak taková změna ovlivní jeho stav.
2. Jak se řeší chybné zařazení případu: vrácením do společné fronty bez odboru, nebo přímým předáním jinému odboru.
3. Kdo smí provést přímé předání mezi odbory a jaké případy tím novému odboru zpřístupní.
4. Jak dlouho a v jaké podobě se uchovává historie při změně odboru. Přiřazení a akce musí být v návrhu entit dohledatelné; přesná pravidla přístupu k historickým záznamům zůstávají otevřená.
5. Zda bude automatické potvrzení přijetí podání z webového formuláře povinné, nebo volitelné.
6. Konkrétní technická potvrzení, výsledky přenosu a případné opakování odeslání pro jednotlivé kanály.

Zprávy, přílohy a historie se v první verzi nemažou.
