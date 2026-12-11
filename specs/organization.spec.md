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

Navržené údaje: operátor, odbor, role v odboru (běžný operátor/admin odboru) a případně platnost přiřazení. Super admin spravuje tato přiřazení a roli admina. V jedné session může být zvoleno jedno z operátorových odborových přiřazení jako aktivní kontext; tento kontext je stav session, nikoli trvalá vlastnost operátora.

## Referent

Osoba nebo externí systém, kterému lze předat zprávu. Referent může být zařazen do jednoho odboru podle současného záměru; možnost více odborů zatím není určena.

Navržené údaje: identifikátor, zobrazovaný název, typ (osoba/systém), kontaktní údaje či integrační identifikátory podle typu a odbor, pokud je přiřazen. Referent zatím nemusí mít přímý účet do UI podatelny.

## Role

- **Admin odboru** spravuje operátory a seznam referentů svého odboru.
- **Super admin** spravuje odbory, přiřazení operátorů k odborům a jejich roli admina.
- **Běžný operátor** pracuje s případy v rozsahu přístupu daném odborem nebo zvláštním přístupem bez odboru.

Zda admin odboru nebo super admin zároveň zpracovává případy, není zatím stanoveno. Návrh proto nepředpokládá, že administrátorská role automaticky znamená přístup k vyřizování případů.

## Vztahy

- odbor má více přiřazení operátorů a může mít více referentů;
- operátor může mít přiřazení k více odborům;
- případ má jeden aktuální odbor nebo žádný; historii změn zařazení zachycují události případu popsané v dokumentu případů a komunikace;
- zpráva předaná referentovi odkazuje na referenta.
