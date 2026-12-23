# Linear Factory

> **Atentie.** Aceasta documentatie este facuta de Agentul Grok. Agentul Grok se ocupa de commit-uri, de `git push` si de numerotarea versiunilor.

**Linear Factory** este o aplicatie web de gestiune pentru o fabrica de componente liniare. Proiectul este realizat pentru **Universitatea Tehnica din Cluj-Napoca (UTCN)**, la disciplina **Programare Orientata pe Obiecte**.

Aplicatia urmareste stocul de bare de otel, comenzile clientilor si solicitarile interne ale fabricii. Operatorul poate adauga si sterge bare, poate plasa o comanda cu alocare Best-Fit, poate finaliza sau anula comanda, poate inregistra cereri de laborator si tichete de asistenta, apoi poate filtra solicitarile si vedea auditul de conformitate.

Datele sunt tinute in memorie. La pornire, `AppConfig` creeaza `FabricaService` si incarca un set de date demo: masinarii, bare, o comanda, cereri de laborator si un tichet.

## Ce face aplicatia

- tine stocul de bare sincronizat cu un arbore Red-Black, folosit la cautarea Best-Fit
- plaseaza comenzi: pentru fiecare bucata se alege cea mai scurta bara care acopera lungimea ceruta
- pastreaza resturile de cel putin 200 mm si le poate taia din nou in aceeasi comanda; sub acest prag, restul se numara ca deseu
- finalizeaza o comanda activa si scoate din stoc barele rezervate pentru ea
- anuleaza o comanda doar daca resturile produse de ea mai sunt disponibile
- inregistreaza cereri de laborator legate de o comanda sau de o masinarie
- deschide tichete de asistenta pentru masinarii si le actualizeaza statusul
- filtreaza solicitarile dupa prioritate, status si masinarie, ordonate dupa scorul de urgenta
- ruleaza un audit pentru masinariile si barele neconforme

Daca stocul nu ajunge pentru toata comanda, alocarea se anuleaza si arborele revine la starea de dinainte.

## Arhitectura

Aplicatia foloseste Spring Boot si Thymeleaf, pe structura MVC.

- **Model:** clasele de domeniu, interfata `Inspectabil`, `RedBlackTree` si `FabricaService`
- **View:** trei pagini HTML randate cu Thymeleaf
- **Controller:** `ComenziController`, `StocController` si `SolicitariController` preiau cererile HTTP, apeleaza serviciul si intorc erorile ca mesaje in pagina

| Pachet | Rol |
| --- | --- |
| `ro.fabrica.linear_factory` | Pornirea aplicatiei |
| `interfaces` | Contractul `Inspectabil` |
| `enums` | Stari si clasificari |
| `model` | Entitatile de domeniu |
| `algorithm` | `RedBlackTree` |
| `exceptii` | Exceptiile de domeniu |
| `service` | `FabricaService` |
| `controller` | Paginile si actiunile web |
| `config` | Bean-ul de serviciu si datele demo |

## Domeniul

`Inspectabil` cere `esteConform()` si `genereazaRaportInspectie()`. Il implementeaza `Masinarie` si `BaraSina`.

`Solicitare` este clasa abstracta pentru id, descriere, prioritate, rol si data. `CerereLaborator` si `TichetAsistenta` calculeaza diferit scorul de urgenta: cererea creste cand termenul este aproape sau depasit, tichetul creste daca masinaria este `DEFECTA`.

- `BaraSina` — cod, material, lungime, status; este conforma de la 200 mm
- `Comanda` — client, lungime, cantitate, status, barele alocate si rezultatul debitarii
- `RezultatAlocare` — barele folosite, resturile, consumul si deseul
- `Masinarie` — status, viteza, toleranta, ore pana la calibrare; este conforma daca este `FUNCTIONALA` si mai are ore pana la calibrare

`RedBlackTree` tine cate o bara pe nod. Compararea se face intai dupa lungime, apoi dupa cod. `findBestFit` gaseste cea mai mica bara care acopera cererea.

Exceptiile de domeniu sunt `DateInvalideException`, `ResursaInexistentaException`, `StareInvalidaException` si `StocInsuficientException`.

## Concepte POO

`Solicitare` este abstracta pentru ca o cerere de laborator si un tichet impart aceleasi date, dar nu acelasi calcul de urgenta.

`Inspectabil` leaga doua tipuri diferite, masinaria si bara, in acelasi audit. Metoda de audit parcurge entitatile si apeleaza `esteConform()`.

`filtreazaSolicitari` este supraincarcata: doar dupa prioritate, sau dupa prioritate si status.

Colectiile folosite sunt `Map` pentru acces dupa id, `List` pentru istoric si sortare, `Set` pentru materialele disponibile. Arborele acopera cautarea celei mai mici bare suficient de lungi.

## Ecrane

- `/` si `/comenzi` — plasare comanda, lista, finalizare si anulare
- `/stoc` — adaugare, materiale, toate barele, ordinea din arbore si audit
- `/solicitari` — cereri, tichete, filtre, evaluare si tabelul masinariilor

## Rulare

Java 21 si Maven wrapper-ul din proiect.

```
.\mvnw.cmd spring-boot:run
```

Aplicatia porneste la [http://localhost:8080](http://localhost:8080).

## Jurnal de versiuni

Acest depozit pastreaza copiile pe versiuni ale proiectului, pe masura ce proiectul este scris. Versiunile sunt in ordine inversa: ultima este prima pe pagina, prima versiune a aplicatiei este la final.

## Versiunea 1.7

**Versiunea 1.7** — s-au corectat bug-urile din serviciu si din `ComenziController`.

`ComenziController` este acum `@Controller`, deci `/` redirectioneaza catre `/comenzi`, iar pagina de comenzi raspunde.

Corecturi:

- id-ul tichetului foloseste formatul `TA-%03d`
- `stergeBaraStoc` scoate bara din `bareStoc` dupa cod
- `finalizeazaComanda` scoate din stoc barele rezervate ale comenzii
- metoda de finalizare se numeste `finalizeazaComanda`
- `Comanda.getCoduriBareAlocate()` intoarce o lista nemodificabila

### Ce exista deja

- proiect Maven Spring Boot 4.2.1, Java 21
- `LinearFactoryApplication`, `application.properties`, `style.css`
- 10 enum-uri si 4 exceptii
- interfata `Inspectabil` si cele 7 clase din `model`
- `RedBlackTree` in pachetul `algorithm`
- `FabricaService` in pachetul `service`
- `AppConfig`, cele 3 pagini si fragmentul de navigare
- `ComenziController`, `StocController` si `SolicitariController`

## Versiunea 1.6

**Versiunea 1.6** — s-a creat `StocController`.

Pachetul `controller` are acum pagina de stoc. `GET /stoc` pune in model barele, ordinea din arbore, materialele si auditul. Materialele sunt trecute intr-o lista, pentru afisarea din pagina.

Operatii:

- `GET /stoc` — lista stocului
- `POST /stoc/adauga` — adauga o bara
- `POST /stoc/{cod}/sterge` — sterge o bara

Erorile de domeniu sunt intoarse ca mesaj dupa redirect.

### Ce exista deja

- proiect Maven Spring Boot 4.2.1, Java 21
- `LinearFactoryApplication`, `application.properties`, `style.css`
- 10 enum-uri si 4 exceptii
- interfata `Inspectabil` si cele 7 clase din `model`
- `RedBlackTree` in pachetul `algorithm`
- `FabricaService` in pachetul `service`
- `AppConfig`, cele 3 pagini si fragmentul de navigare
- `ComenziController` si `SolicitariController`

## Versiunea 1.5

**Versiunea 1.5** — s-au creat paginile si a inceput pachetul `controller`.

Au aparut cele 3 pagini Thymeleaf, fragmentul de navigare, `AppConfig` si primele controllere. `FabricaService` ramane neschimbat fata de 1.4.

Pagini:

- `comenzi.html` — formular de plasare, lista comenzilor, finalizare si anulare
- `stoc.html` — adaugare bara, materiale, stoc, arbore Best-Fit si audit
- `solicitari.html` — cereri de laborator, tichete, filtre si tabelul masinariilor
- `fragments/nav.html` — navigarea dintre cele 3 pagini

Controllere:

- `ComenziController` — `GET /` redirectioneaza catre `/comenzi`; `GET /comenzi` afiseaza lista; `POST /comenzi/plaseaza`, `POST /comenzi/{id}/finalizeaza` si `POST /comenzi/{id}/anuleaza` apeleaza serviciul si intorc mesajul prin redirect
- `StocController` — clasa creata, inca goala
- `SolicitariController` — clasa creata, inca goala

`AppConfig` creeaza bean-ul `FabricaService` si apeleaza `incarcaDateDemo` la pornire.

### Ce exista deja

- proiect Maven Spring Boot 4.2.1, Java 21
- `LinearFactoryApplication`, `application.properties`, `style.css`
- 10 enum-uri si 4 exceptii
- interfata `Inspectabil` si cele 7 clase din `model`
- `RedBlackTree` in pachetul `algorithm`
- `FabricaService` in pachetul `service`

## Versiunea 1.4

**Versiunea 1.4** — s-a creat `FabricaService`.

Pachetul `service` tine stocul, comenzile, masinariile si solicitarile in memorie. Arborele Best-Fit este folosit la plasarea comenzii.

Operatii:

- `adaugaBaraStoc`, `stergeBaraStoc`
- `plaseazaComandaBestFit` — alocare Best-Fit, cu rollback daca stocul nu ajunge
- `finalieazaComanda`, `anuleazaComanda`
- `creeazaCerereLaborator`, `evalueazaCerere`
- `creeazaTichetAsistenta`, `actualizeazaTichet`
- `filtreazaSolicitari` (supraincarcata), `filtreazaTicheteDupaMasinarie`, `executaAuditConformitate`
- `incarcaDateDemo` — 3 masinarii, 5 bare, 1 comanda, 2 cereri de laborator si 1 tichet

> **AI.** Datele din `incarcaDateDemo` sunt generate cu AI.

### Ce s-a actualizat din 1.2

- `CerereLaborator` are metoda `evalueaza`
- `Comanda` foloseste `adaugaCodBaraAlocata`
- `RezultatAlocare` pastreaza `resturiRefolosibile` intr-o lista nemodificabila

## Versiunea 1.3

**Versiunea 1.3** — s-a creat `RedBlackTree`.

Pachetul `algorithm` contine arborele rosu-negru pentru bare. Compararea se face intai dupa `lungimeMm`, apoi dupa `cod`. Un nod tine o singura bara. Nodul `NIL` este santinela.

Operatii:

- `insert(BaraSina)` — inserare si reechilibrare
- `remove(BaraSina)` — stergere si reechilibrare
- `findBestFit(int)` — cea mai mica bara a carei lungime acopera cererea
- `inOrdine()` — barele sortate crescator

> **AI.** Pentru arbore s-a folosit AI la functiile de inserare si de reparare: `insert`, `reparaInserare` si `reparaStergere`.

### Ce exista deja

- proiect Maven Spring Boot 4.2.1, Java 21
- `LinearFactoryApplication`, `application.properties`, `style.css`
- 10 enum-uri si 4 exceptii
- interfata `Inspectabil` si cele 7 clase din `model`

## Versiunea 1.2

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

## Versiunea 1.1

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

## Versiunea 1.0

**Versiunea 1.0** — s-a creat scheletul initial al proiectului.

Proiectul porneste de la zero: o aplicatie Spring Boot goala, pregatita pentru pagini web cu Thymeleaf. In aceasta versiune exista doar structura de baza. Logica fabricii, paginile si stilizarea vor fi adaugate in versiunile urmatoare.

### Ce exista in 1.0

- proiect Maven Spring Boot 4.2.1, Java 21
- dependinte: `spring-boot-starter-webmvc` si `spring-boot-starter-thymeleaf`
- `LinearFactoryApplication` — pornirea aplicatiei
- `application.properties` cu numele `linear-factory`
- folderul `static/css` cu `style.css`
