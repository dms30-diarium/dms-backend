Välj språk: [English](README.md) | [Svenska](README_sv_SE.md)

# DMS Backend

## Om projektet

DMS Backend är ett open source-projekt som innehåller backend-komponenter för en dokumenthanteringslösning (Document Management System, DMS).

Projektet är utvecklat i **Java** och använder **Apache Maven** för byggprocess och paketering.

Lösningen är uppdelad i separata moduler för kärnfunktionalitet och paketering.

Projektet är tänkt att kunna användas tillsammans med **DMS Frontend**, som demonstrerar hur ett Angular-baserat användargränssnitt kan distribueras på Nuxeo Platform.

## Teknik och arkitektur

Projektet använder följande tekniker:

- **Java:** Programmeringsspråk för backend-komponenterna.
- **Apache Maven:** Verktyg för byggprocess och paketering.
- **Modulär arkitektur:** Separation mellan kärnfunktionalitet och distributionspaketering.

Projektet innehåller två huvudsakliga moduler:

- **`dms-backend-core`** – Modul för backend-komponenternas kärnfunktionalitet.
- **`dms-backend-package`** – Modul för paketering och distribution.

Den modulära strukturen gör det möjligt att vidareutveckla backend-funktionalitet separat från paketeringen.

## Förutsättningar

För att bygga projektet krävs:

- Java Development Kit (JDK).
- Apache Maven.
- Tillgång till eventuella externa Maven-beroenden.

> **Observera:** Exakt JDK-version och eventuella krav på privata beroenden behöver verifieras mot projektets Maven-konfiguration.

## Installation och byggning

### 1. Klona projektet

```bash
git clone https://github.com/dms30-diarium/dms-backend.git
cd dms-backend
```

### 2. Bygg projektet med Maven

```bash
mvn clean install
```

Byggprocessen utgår från projektets övergripande `pom.xml` och omfattar de moduler som ingår i Maven-konfigurationen.

## Användningsområden

Projektet kan användas som teknisk utgångspunkt för:

- Utveckling av backend-komponenter för dokumenthanteringssystem.
- Vidareutveckling av verksamhetsanpassad funktionalitet.
- Modulär utveckling och paketering av Java-komponenter.
- Integration med frontend-applikationer och dokumenthanteringsplattformar.

## Projektets omfattning

DMS Backend tillhandahåller en modulär struktur för utveckling och paketering av backend-komponenter.

Projektet ska inte betraktas som ett komplett dokument- eller ärendehanteringssystem, utan som en teknisk grund för vidareutveckling.

## Licens

Projektet är publikt tillgängligt på GitHub.

> **TODO:** Verifiera vilken licens som gäller för projektet och komplettera detta avsnitt med korrekt licensinformation.

## Bidra till projektet

Bidrag till projektets vidareutveckling är välkomna. Du kan bidra genom att rapportera fel, föreslå förbättringar, utveckla funktionalitet eller förbättra dokumentationen.

### Så här bidrar du

1. Skapa en **fork** av projektet på GitHub.
2. Skapa en ny **branch** för dina ändringar.
3. Genomför och testa dina ändringar.
4. Skapa en **Pull Request** med en tydlig beskrivning av ändringarna.

### Rapportera fel och föreslå förbättringar

Använd GitHub Issues för att:

- Rapportera buggar och tekniska problem.
- Föreslå nya funktioner eller förbättringar.
- Diskutera tekniska lösningar och utvecklingsidéer.
- Föreslå förbättringar av dokumentationen.

Beskriv gärna problemet, hur det kan återskapas och vilket resultat som förväntas.

Alla bidrag bör följa projektets befintliga kodstruktur och utvecklingsprinciper.

## Källkod

Projektets källkod finns på GitHub:

- [dms30-diarium/dms-backend](https://github.com/dms30-diarium/dms-backend)
