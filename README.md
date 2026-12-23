# Linear Factory — jurnal de versiuni

> **Atentie.** Aceasta documentatie este facuta de Agentul Grok. Agentul Grok se ocupa de commit-uri, de `git push` si de numerotarea versiunilor.

Acest depozit pastreaza copiile pe versiuni ale proiectului de facultate **Linear Factory**, pe masura ce proiectul este scris.

## Versiunea curenta: 1.2

**Versiunea 1.2** — s-au creat interfata `Inspectabil` si clasele de model.

Peste enum-uri si exceptii au aparut pachetul `interfaces` si pachetul `model`. Serviciul, arborele, paginile si controllerele inca nu sunt scrise.

### Ce s-a creat in 1.2

Interfata `Inspectabil`:

- `boolean esteConform()`
- `String genereazaRaportInspectie()`

Clase de model:

- `BaraSina` — implementeaza `Inspectabil`; cod, material, lungime, status; `marcheazaRezervata()`, `marcheazaDisponibila()`; lungimea minima refolosibila este 200 mm
- `RezultatAlocare` — bare folosite, resturi, material consumat, deseu
- `Comanda` — client, lungime, cantitate, status implicit `ACTIVA`; `esteActiva()`, `finalizeaza()`, `anuleaza()`, `adaugaCodBare()`
- `Masinarie` — implementeaza `Inspectabil`; este conforma daca statusul este `FUNCTIONALA` si mai are ore pana la calibrare
- `Solicitare` — clasa abstracta cu `getStatusText()`, `esteDeschisa()`, `calculeazaScorUrgenta()`
- `CerereLaborator` — extinde `Solicitare`; test, termen, referinta, status implicit `DESCHISA`; scorul creste daca termenul este aproape sau depasit
- `TichetAsistenta` — extinde `Solicitare`; masinarie, status implicit `DESCHIS`; `actualizeazaStatus()`; scorul creste daca masinaria este `DEFECTA`

### Ce s-a actualizat din 1.1

- `StatusMasinarie` are acum valorile `FUNCTIONALA`, `MENTENANTA`, `DEFECTA`
- exceptia de resursa inexistenta se numeste `ResursaInexistentaException`

### Ce exista deja

- proiect Maven Spring Boot 4.2.1, Java 21
- `LinearFactoryApplication`, `application.properties`, `style.css`
- 10 enum-uri si 4 exceptii

### Rulare

```
.\mvnw.cmd spring-boot:run
```

Aplicatia porneste la [http://localhost:8080](http://localhost:8080).

## Istoric

| Versiune | Ce s-a creat |
| --- | --- |
| 1.0 | Schelet Spring Boot: `pom.xml`, clasa de pornire, `application.properties` si `style.css`. |
| 1.1 | Pachetul `enums` cu 10 enum-uri si pachetul `exceptii` cu 4 exceptii. |
| 1.2 | Interfata `Inspectabil` si cele 7 clase din `model`. `StatusMasinarie` a primit valorile, iar exceptia de resursa inexistenta a fost redenumita. |
