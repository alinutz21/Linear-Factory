# Linear Factory — jurnal de versiuni

> **Atentie.** Aceasta documentatie este facuta de Agentul Grok. Agentul Grok se ocupa de commit-uri, de `git push` si de numerotarea versiunilor.

Acest depozit pastreaza copiile pe versiuni ale proiectului de facultate **Linear Factory**, pe masura ce proiectul este scris.

## Versiunea curenta: 1.0

**Versiunea 1.0** — s-a creat punctul de plecare al rescrierii.

Agentul Grok a analizat folderul de lucru din `linear-factory` in starea de la creare.

### Ce exista in 1.0

- proiect Maven Spring Boot 4.2.1, Java 21
- dependinte: `spring-boot-starter-webmvc`, `spring-boot-starter-thymeleaf` si pachetele de test
- `LinearFactoryApplication` — pornirea aplicatiei
- `application.properties` cu numele `linear-factory`
- `style.css` — stilul vechi, pastrat
- teste ramase din varianta compacta: `LinearFactoryApplicationTests`, `PaginiWebTest`, `FabricaServiceTest`

### Ce lipseste fata de varianta compacta anterioara

- enum-urile de domeniu
- interfata `Inspectabil`
- exceptiile checked
- clasele de model
- `RedBlackTree`
- `FabricaService` si `AppConfig`
- cele 3 controllere
- paginile `comenzi.html`, `stoc.html`, `solicitari.html` si fragmentul de navigare

### Rulare

Dupa ce proiectul este rescris destul cat sa compileze:

```
.\mvnw.cmd spring-boot:run
```

## Istoric

| Versiune | Ce s-a creat |
| --- | --- |
| 1.0 | Repo nou de versiuni. Snapshot al rescrierii: schelet Spring Boot, CSS si testele vechi; logica de domeniu si paginile sunt scoase. |
