# Podatelna

Systém organizuje komunikaci úřadu s občany a dalšími subjekty. Příchozí zprávy se evidují a operátor rozhoduje, zda je vyřídí sám, zařadí pod odbor, nebo předá referentovi. Ze systému lze odesílat odpovědi. Související komunikace a její historie se sdružují do případu.

První verze podporuje e-mail. Datový model má umožnit i další typy zpráv, například zprávy z datových schránek nebo napojení na spisový systém.

## Pojmy a role

### Úřad
Subjekt, který vlastní podatelnu a odpovídá za vyřizování zpráv.

### Komunikační protistrana
Osoba, organizace nebo systém mimo podatelnu, se kterým úřad komunikuje. Občan je jedním z možných typů protistrany.

### Zpráva
Jednotka komunikačního toku, příchozí nebo odchozí. Může obsahovat metadata, například předmět, tělo v textové či HTML podobě a přílohy. Do budoucna může obsahovat i strukturovaný nebo proprietární obsah.

Pracovní seznam stavů zprávy zůstává: nová, předaná, odmítnutá, k odeslání a odeslaná. Jejich přesné významy a přechody je třeba dopracovat samostatně; nesměšují se se stavem případu ani s výsledkem doručení e-mailu.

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
5. Přesná definice stavů zprávy a jejich přechodů.

Zprávy, přílohy a historie se v první verzi nemažou.
