# Specifikace entit: organizace a přístupy

Tento dokument navrhuje logické entity pro organizační strukturu a uživatelské přístupy. Návrh připravuje hranice pro budoucí workflow, ale nerozhoduje otevřená pravidla přeřazování případů mezi odbory.

## Department (Odbor)

Organizační část úřadu odpovědná za určitou agendu.

Navržené údaje: identifikátor, název, případně popis a příznak aktivního/neaktivního odboru. Odbor může mít více operátorů, adminů odboru a referentů. Případ má nejvýše jeden aktuální odbor, případně žádný.

## Operator (Operátor)

Uživatel podatelny, který pracuje s případy a zprávami.

Navržené údaje: identifikátor, přihlašovací identita spravovaná autentizační vrstvou, zobrazované jméno a příznak aktivního účtu. Heslo ani autentizační tajemství nejsou součástí této doménové entity.

Operátor může být přiřazen k více odborům. Odbor určuje, které případy může operátor běžně vidět. Operátor bez přiřazeného odboru má podle aktuálního záměru přístup napříč odbory a může případy zařazovat.

## OperatorDepartmentMembership (Přiřazení operátora k odboru)

Propojuje operátora a odbor. Umožňuje více odborových přiřazení jednoho operátora a uchování informace, že admin odboru smí spravovat jen svůj odbor.

Navržené údaje: operátor, odbor, role v odboru (běžný operátor/admin odboru), platnost přiřazení a příznak platného/neplatného přiřazení. Super admin spravuje tato přiřazení a roli admina. V jedné session může být zvoleno jedno z operátorových odborových přiřazení jako aktivní kontext; tento kontext je stav session, nikoli trvalá vlastnost operátora.

## Referent

Osoba nebo externí systém, kterému lze předat zprávu. Referent může být zařazen do jednoho odboru podle současného záměru; možnost více odborů zatím není určena.

Navržené údaje: identifikátor, zobrazovaný název, typ (osoba/systém), kontaktní údaje či integrační identifikátory podle typu, odbor, pokud je přiřazen, a příznak aktivního/neaktivního referenta. Referent zatím nemusí mít přímý účet do UI podatelny.

## Zneplatnění záznamů

Organizační a konfigurační záznamy se fyzicky nemažou, aby zůstala zachována integrita databáze a historické vazby. Operace odstranění v API znamená zneplatnění záznamu. Odbor, operátor, přiřazení, referent i kanál proto musí nést příznak platnosti nebo neaktivity; již existující vazby na záznam zůstávají zachovány.

## Role

- **Admin odboru** spravuje organizační údaje svého odboru, operátory a seznam referentů. Administrátorská role sama o sobě nedává oprávnění zpracovávat případy.
- **Super admin** spravuje odbory, přiřazení operátorů k odborům, jejich administrátorské role a nastavení podatelny. Administrátorská role sama o sobě nedává oprávnění zpracovávat případy.
- **Běžný operátor** pracuje s případy v rozsahu přístupu daném odborem nebo zvláštním přístupem bez odboru.

Administrátorské role nezahrnují zpracování případů. Případná oprávnění k vyřizování se přidělují odděleně.

Nastavení komunikačních kanálů je součástí entity `Channel` a spravuje se přes UI. Netajné endpointové parametry se ukládají v poli `parameters` jako JSON podle typu kanálu. Přístupová tajemství jsou oddělená v poli `secrets`; běžné CRUD je nesmí vracet ani měnit. Pro jejich změnu slouží samostatná operace API, která přijme otevřený JSON objekt, celý obsah tajemství nahradí a v odpovědi tajemství nevrací. Uložený formát určuje aktivní `SECRETS_CIPHER` (výchozí `AES-256-GCM`; `plain` jen při výslovném ladicím nastavení); obecný klíč `SECRETS_KEY` patří do externí konfigurace, nikoli do entity. Hesla operátorů nejsou kanálová tajemství a autentizační vrstva je ukládá pouze jako jednosměrné hashe.

## Předávání případů mezi odbory

Operátor může v detailu případu ve stavu „nový“ nebo „otevřený“ předat případ přímo jinému odboru; UI mu nabídne seznam odborů, aby nemusel případ vracet do společné fronty. Operátor odboru při tomto předání nevidí referenty cílového odboru a nemůže případ předat jejich jménem.

Operátor odboru může případ vrátit do společné fronty bez odboru, pokud do jeho odboru nepatří. Operátor bez aktivního odboru (hlavní operátor) může případ vrátit do společné fronty také, například při opravě chybného zařazení. Změny zařazení nemění neměnný kanál případu.

## Vztahy

- odbor má více přiřazení operátorů a může mít více referentů;
- operátor může mít přiřazení k více odborům;
- případ má jeden aktuální odbor nebo žádný; historii změn zařazení zachycují události případu popsané v dokumentu případů a komunikace;
- kanál může určit výchozí odbor pro automatické zařazení případu; následná změna odboru nemění kanál;
- zpráva předaná referentovi odkazuje na referenta.
