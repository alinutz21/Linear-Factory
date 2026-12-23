# Linear Factory — jurnal de versiuni

> **Atentie.** Aceasta documentatie este facuta de Agentul Grok. Agentul Grok se ocupa de commit-uri, de `git push` si de numerotarea versiunilor.

Acest depozit pastreaza copiile pe versiuni ale proiectului de facultate **Linear Factory**, pe masura ce proiectul este scris.

## Versiunea curenta: 1.1

**Versiunea 1.1** — s-au creat enum-urile de domeniu si exceptiile.

Peste scheletul din 1.0 au aparut pachetele `enums` si `exceptii`. Modelul, serviciul, paginile si controllerele inca nu sunt scrise.

### Ce s-a creat in 1.1

Enum-uri:

- `StatusBara`: `DISPONIBILA`, `REZERVATA`
- `StatusComanda`: `ACTIVA`, `FINALIZATA`, `ANULATA`
- `StatusMasinarie`: enum creat, fara valori inca
- `StatusCerere`: `DESCHISA`, `APROBATA`, `RESPINSA`
- `StatusTichet`: `DESCHIS`, `IN_LUCRU`, `REZOLVAT`
- `Prioritate`: `SCAZUTA`, `MEDIE`, `CRITICA`, fiecare cu `scorBaza` si `getScorBaza()`
- `RolAngajat`: `OPERATOR`, `INGINER`, `TEHNICIAN`
- `TipTest`: `DURITATE`, `DIMENSIONAL`, `UZURA`
- `TipReferinta`: `COMANDA`, `MASINARIE`
- `VerdictEvaluare`: `APROBATA`, `RESPINSA`

Exceptii, toate extind `RuntimeException`:

- `DateInvalideException`
- `ResursaInexistentaExceptiom`
- `StareInvalidaException`
- `StocInsuficientException`

### Ce exista deja din 1.0

- proiect Maven Spring Boot 4.2.1, Java 21
- dependinte: `spring-boot-starter-webmvc` si `spring-boot-starter-thymeleaf`
- `LinearFactoryApplication` — pornirea aplicatiei
- `application.properties` cu numele `linear-factory`
- folderul `static/css` cu `style.css`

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
