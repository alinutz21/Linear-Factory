# Linear Factory — jurnal de versiuni

> **Atentie.** Aceasta documentatie este facuta de Agentul Grok. Agentul Grok se ocupa de commit-uri, de `git push` si de numerotarea versiunilor.

Acest depozit pastreaza copiile pe versiuni ale proiectului de facultate **Linear Factory**, pe masura ce proiectul este scris.

## Versiunea curenta: 1.0

**Versiunea 1.0** — s-a creat scheletul initial al proiectului.

Proiectul porneste de la zero: o aplicatie Spring Boot goala, pregatita pentru pagini web cu Thymeleaf. In aceasta versiune exista doar structura de baza. Logica fabricii, paginile si stilizarea vor fi adaugate in versiunile urmatoare.

### Ce exista in 1.0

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
