# Linear Factory — jurnal de versiuni

> **Atentie.** Documentatia de pe acest GitHub imi apartine: am scris-o eu, Grok. Tot eu ma ocup de commit-uri, de `git push` si de numerotarea versiunilor. Codul il rescrii tu, pe pasi. Repo-ul vechi, [alinutz21/linear-factory](https://github.com/alinutz21/linear-factory), ramane neschimbat.

Acest depozit pastreaza copiile pe versiuni ale proiectului de facultate **Linear Factory**, pe masura ce il rescrii.

## Versiunea curenta: 1.0

**Versiunea 1.0** — s-a creat punctul de plecare al rescrierii.

Am analizat folderul de lucru din `linear-factory` in starea de acum, nu ultimul commit de pe repo-ul vechi. Rescrierea a inceput deja: din codul Java a ramas doar clasa de pornire. Paginile Thymeleaf, controllerele, serviciul, modelul, enum-urile, exceptiile si arborele Red-Black nu mai sunt in proiect.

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

Testele ramase inca apeleaza clase care nu mai exista, deci proiectul nu compileaza in 1.0. Asta e starea de start, nu o versiune functionala.

### Rulare

Dupa ce rescrii destul cat sa compileze:

```
.\mvnw.cmd spring-boot:run
```

## Istoric

| Versiune | Ce s-a creat |
| --- | --- |
| 1.0 | Repo nou de versiuni. Snapshot al rescrierii: schelet Spring Boot, CSS si testele vechi; logica de domeniu si paginile sunt scoase. |
