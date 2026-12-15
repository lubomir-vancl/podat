# Podatelna

Podatelna je experimentální backend pro evidenci a vyřizování komunikace úřadu s občany a dalšími subjekty. Příchozí zprávy lze zařadit jako nové případy, připojit k existujícím případům nebo odmítnout. Případy a zprávy mají časovou historii a mohou být předávány mezi odbory a referenty.

Projekt aktuálně obsahuje REST API, doménový model a plánované zpracování e-mailů. Konfigurace jednotlivých komunikačních kanálů je uložena v databázi; jejich přístupová tajemství lze měnit samostatně a ukládají se šifrovaně. Datové schránky a další části workflow jsou předmětem dalšího vývoje.

## Technologie

- Java 17 a Spring Boot
- Spring Web, Spring Data JPA a Jakarta Validation
- PostgreSQL; H2 pro testy
- Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Spuštění

Pro lokální vývoj je připraven PostgreSQL v Docker Compose:

```bash
docker compose up -d
./mvnw spring-boot:run
```

Na Windows lze místo `./mvnw` použít `mvnw.cmd`. Aplikační nastavení databáze a integrací se řídí konfigurací prostředí.

## Specifikace

Projekt používá Spec-Driven Development (SDD). Přehled doménových specifikací je v [specs/index.md](specs/index.md), technický plán a úkoly jsou v [specs/plan.md](specs/plan.md) a [specs/tasks.md](specs/tasks.md).

> Jde o zkušební projekt určený k získávání zkušeností s vývojem za pomoci AI a metodiky Spec-Driven Development (SDD).
