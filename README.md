# Linear Factory — jurnal de versiuni

> **Atentie.** Aceasta documentatie este facuta de Agentul Grok. Agentul Grok se ocupa de commit-uri, de `git push` si de numerotarea versiunilor.

Acest depozit pastreaza copiile pe versiuni ale proiectului de facultate **Linear Factory**, pe masura ce proiectul este scris.

## Versiunea curenta: 1.3

**Versiunea 1.3** — s-a creat `RedBlackTree`.

Pachetul `algorithm` contine arborele rosu-negru pentru bare. Compararea se face intai dupa `lungimeMm`, apoi dupa `cod`. Un nod tine o singura bara. Nodul `NIL` este santinela.

Operatii:

- `insert(BaraSina)` — inserare si reechilibrare
- `remove(BaraSina)` — stergere si reechilibrare
- `findBestFit(int)` — cea mai mica bara a carei lungime acopera cererea
- `inOrdine()` — barele sortate crescator

> **AI.** Pentru arbore s-a folosit AI doar la functiile de inserare si de reparare: `insert`, `reparaInserare` si `reparaStergere`. Restul clasei si restul proiectului nu intra in aceasta nota.

### Ce exista deja

- proiect Maven Spring Boot 4.2.1, Java 21
- `LinearFactoryApplication`, `application.properties`, `style.css`
- 10 enum-uri si 4 exceptii
- interfata `Inspectabil` si cele 7 clase din `model`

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
| 1.3 | `RedBlackTree` in pachetul `algorithm`. AI a fost folosit doar pentru `insert`, `reparaInserare` si `reparaStergere`. |
