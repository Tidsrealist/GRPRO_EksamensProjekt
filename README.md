# GRPRO Eksamensprojekt
Eksamensprojekt i Grundlæggende Programmering (GRPRO) af Ali, Hassel og Mathias.

Projektet er en simulation af en lille mini-verden, hvor interaktive aktører som dyr og planter lever, konkurrerer og udvikler sig. Simulationen er skrevet i Java og bygger på `itumulator`-biblioteket, som står for selve verdenen og det visuelle vindue.

## Formål
- Udvikle en simulation af liv med interaktive aktører såsom dyr og planter.
- Hver uge introduceres et nyt tema, der bygger videre på tidligere implementeringer.
- Bruge Java til at implementere klasser, metoder, interfaces og collections.
- Dokumentere og teste systematisk for at sikre programmets korrekthed.
- Skabe en visuel og funktionel mini-verden, hvor aktørerne lever, konkurrerer og udvikler sig.

## Sådan fungere programmet

Programmet start i `Main`, som gør følgende:

1. Lader brugeren vælge en input-fil via konsollen.
2. Indlæser og fortolker filen med `InputParser` og får et `WorldInfo`-objekt med verdens størrelse og indhold.
3. opretter verdenen med `WorldSetup` og placerer alle aktører ud fra input-filen.
4. Åbner simulationsvindue og kører simulationen.

## Kom i gang
### Krav
- Java JDK-27
- `itumulator`-biblioteket
- IntelliJ IDEA anbefales

### Installation og kørsel

1. Klon repo:
   ``` git clone https://github.com/Tidsrealist/GRPRO_EksamensProjekt.git ```
2. Åbn mappen `grpro_project-2` i IntelliJ.
3. Sørg for, at `itumulator`-biblioteket er tilføjet til projektet.
4. Kør klassen `Main`.
5. Vælg en input-fil, når programmet beder om det i konsollen.


Eksempel på uge valg:

![Missing picture](https://github.com/Tidsrealist/GRPRO_EksamensProjekt/blob/main/SelectWeek.png)

Eksempel på fil valg:

![Missing picture](https://github.com/Tidsrealist/GRPRO_EksamensProjekt/blob/main/SelectFile.png)

### Input filer 

Input-filerne beskriver verdenens størrelse og hvilke aktører der skal placeres i den

Eksempel
```
12
rabbit 2-4
wolf 2
bear 2
grass 10
carcass fungi 5-10
carcass 4
```

Alle input filerne ligger under deres tilsvarende uger inden i `grpro_project-2/resources/data`

## Tests

Alle tests ligger under `grpro_project-2/Tests/Tests`

## Forfattere

- Ali Al Emmari 
- Hassel Tusnelda Madsbad Lauritzen 
- Mathias Portocarrero Andersen
