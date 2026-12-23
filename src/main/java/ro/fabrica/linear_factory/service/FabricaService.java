package ro.fabrica.linear_factory.service;

import ro.fabrica.linear_factory.algorithm.RedBlackTree;
import ro.fabrica.linear_factory.enums.*;
import ro.fabrica.linear_factory.exceptii.DateInvalideException;
import ro.fabrica.linear_factory.exceptii.ResursaInexistentaException;
import ro.fabrica.linear_factory.exceptii.StareInvalidaException;
import ro.fabrica.linear_factory.exceptii.StocInsuficientException;
import ro.fabrica.linear_factory.interfaces.Inspectabil;
import ro.fabrica.linear_factory.model.*;

import java.time.LocalDate;
import java.util.*;

public class FabricaService {
    private final Map<String, Masinarie> masinarii = new LinkedHashMap<>();
    private final Map<String, Comanda> comenzi = new LinkedHashMap<>();
    private final Map<String, BaraSina> bareStoc = new LinkedHashMap<>();
    private final List<Solicitare> solicitari = new ArrayList<>();
    private final Set<String> materialeDisponibile = new LinkedHashSet<>();
    private final RedBlackTree arboreBestFit = new RedBlackTree();

    private int contorCereri = 0;
    private int contorTichete = 0;
    private int contorComenzi = 0;
    private int contorResturi = 0;

    private boolean esteGol(String text){
        return text == null || text.isBlank();
    }

    private BaraSina obtineBara(String cod) throws ResursaInexistentaException{
        if(esteGol(cod)) {
            throw new ResursaInexistentaException("Codul barei este gol.");
        }
        BaraSina bara = bareStoc.get(cod.trim());
        if(bara == null){
            throw new ResursaInexistentaException("Bara cu codul " + cod.trim() + " nu exista in stoc.");
        }
        return bara;
    }

    private Comanda obtineComanda(String idComanda) throws ResursaInexistentaException {
        if(esteGol(idComanda)) {
            throw new ResursaInexistentaException("ID-ul comenzii este gol.");
        }
        Comanda comanda = comenzi.get(idComanda.trim());
        if(comanda == null){
            throw new ResursaInexistentaException("Comanda cu ID " + idComanda.trim() + " nu exista.");
        }
        return comanda;
    }

    private void actualizeazaMaterialeDisponibile(){
        materialeDisponibile.clear();
        for(BaraSina bara : bareStoc.values()){
            if(bara.getStatus() == StatusBara.DISPONIBILA){
                materialeDisponibile.add(bara.getMaterial());
            }
        }
    }

    public void adaugaMasinarie(Masinarie masinarie) throws DateInvalideException{
        if(masinarie == null || esteGol(masinarie.getId())){
            throw new DateInvalideException("Masinaria sau ID-ul ei nu poate fi gol.");
        }
        if(masinarii.containsKey(masinarie.getId())){
            throw new DateInvalideException("Exista deja o masinarie cu ID-ul: " + masinarie.getId());
        }
        masinarii.put(masinarie.getId(),masinarie);
    }

    public BaraSina adaugaBaraStoc(String cod, String material, int lungimeMm) throws DateInvalideException{
        if (esteGol(cod)) {
            throw new DateInvalideException("Codul barei este obligatoriu.");
        }
        if (bareStoc.containsKey(cod.trim())) {
            throw new DateInvalideException("Exista deja o bara cu codul: " + cod.trim());
        }
        if (esteGol(material)) {
            throw new DateInvalideException("Materialul barei este obligatoriu.");
        }
        if (lungimeMm <= 0) {
            throw new DateInvalideException("Lungimea barei trebuie sa fie strict pozitiva.");
        }
        BaraSina bara = new BaraSina(cod.trim(),material.trim(),lungimeMm,StatusBara.DISPONIBILA);
        bareStoc.put(bara.getCod(),bara);
        arboreBestFit.insert(bara);
        materialeDisponibile.add(bara.getMaterial());
        return bara;
    }

    public void stergeBaraStoc(String cod) throws ResursaInexistentaException, StareInvalidaException{
        BaraSina bara = obtineBara(cod);
        if(bara.getStatus() == StatusBara.REZERVATA){
            throw new StareInvalidaException("Bara " + bara.getCod() + " este rezervata si nu poate fi stearsa.");
        }
        arboreBestFit.remove(bara);
        bareStoc.remove(bara.getCod());
        actualizeazaMaterialeDisponibile();
    }

    public Comanda plaseazaComandaBestFit(String numeClient, int lungimeMm, int cantitate) throws  DateInvalideException, StocInsuficientException {
        if (esteGol(numeClient)) {
            throw new DateInvalideException("Numele clientului este obligatoriu.");
        }
        if (lungimeMm <= 0 || cantitate <= 0) {
            throw new DateInvalideException("Lungimea si cantitatea trebuie sa fie strict pozitive.");
        }

        List<BaraSina> bareOriginaleExtrase = new ArrayList<>();
        List<BaraSina> resturiActive = new ArrayList<>();
        int deseuTotalMm = 0;
        int contorResturiInitial = contorResturi;

        for(int i = 0;i<cantitate;i++){
            BaraSina candidat = arboreBestFit.findBestFit(lungimeMm);
            if(candidat == null){
                // comanda nu se poate acoperi: scoatem resturile temporare si punem barele originale la loc
                for(BaraSina restTemp : resturiActive){
                    arboreBestFit.remove(restTemp);
                }
                for(BaraSina baraOrig : bareOriginaleExtrase){
                    arboreBestFit.insert(baraOrig);
                }
                contorResturi = contorResturiInitial;
                throw new StocInsuficientException(
                        "Stoc insuficient: s-au putut acoperi doar " + i + " din " + cantitate + " bucati.");
            }
            arboreBestFit.remove(candidat);
            if(!resturiActive.remove(candidat)){
                bareOriginaleExtrase.add(candidat);
            }

            int restMm = candidat.getLungimeMm() - lungimeMm;
            if(restMm >= BaraSina.LUNGIMEA_MINIMA_REFOLOSIBILA){
                String codRest = String.format("REST-%03d", ++contorResturi);
                BaraSina baraRest = new BaraSina(codRest, candidat.getMaterial(), restMm, StatusBara.DISPONIBILA);
                arboreBestFit.insert(baraRest);
                resturiActive.add(baraRest);
            } else {
                deseuTotalMm += restMm;
            }
        }
        String idComanda = String.format("CMD-%03d", ++contorComenzi);
        Comanda comanda = new Comanda(idComanda, numeClient.trim(), lungimeMm, cantitate, LocalDate.now());
        for (BaraSina bara : bareOriginaleExtrase) {
            bara.marcheazaRezervata();
            comanda.adaugaCodBaraAlocata(bara.getCod());
        }
        for (BaraSina rest : resturiActive) {
            bareStoc.put(rest.getCod(), rest);
        }

        int materialConsumatMm = lungimeMm * cantitate + deseuTotalMm;
        comanda.setRezultatAlocare(new RezultatAlocare(
                bareOriginaleExtrase, resturiActive, materialConsumatMm, deseuTotalMm));
        comenzi.put(idComanda, comanda);
        actualizeazaMaterialeDisponibile();
        return comanda;
    }

    public void finalizeazaComanda(String idComanda) throws ResursaInexistentaException, StareInvalidaException {
        Comanda comanda = obtineComanda(idComanda);
        if(!comanda.esteActiva()){
            throw new StareInvalidaException(
                    "Doar o comanda activa poate fi finalizata (status curent: " + comanda.getStatus() + ").");
        }
        for (String codBara : comanda.getCoduriBareAlocate()) {
            bareStoc.remove(codBara);
        }
        comanda.finalizeaza();
        actualizeazaMaterialeDisponibile();
    }

    public void anuleazaComanda(String idComanda) throws ResursaInexistentaException, StareInvalidaException{
        Comanda comanda = obtineComanda(idComanda);
        if(comanda.getStatus() == StatusComanda.FINALIZATA){
            throw new StareInvalidaException("Comanda " + comanda.getId() + " a fost deja finalizata.");
        }
        if (comanda.getStatus() == StatusComanda.ANULATA) {
            throw new StareInvalidaException("Comanda " + comanda.getId() + " a fost deja anulata.");
        }
        RezultatAlocare rezultat = comanda.getRezultatAlocare();
        if(rezultat != null){
            for (BaraSina rest : rezultat.getResturiRefolosibile()) {
                BaraSina restInStoc = bareStoc.get(rest.getCod());
                if (restInStoc == null || restInStoc.getStatus() != StatusBara.DISPONIBILA) {
                    throw new StareInvalidaException(
                            "Comanda nu poate fi anulata: restul " + rest.getCod() + " nu mai este disponibil.");
                }
            }
            for (BaraSina rest : rezultat.getResturiRefolosibile()) {
                BaraSina eliminat = bareStoc.remove(rest.getCod());
                if (eliminat != null) {
                    arboreBestFit.remove(eliminat);
                }
            }
        }
        for (String codBara : comanda.getCoduriBareAlocate()) {
            BaraSina bara = bareStoc.get(codBara);
            if (bara != null && bara.getStatus() == StatusBara.REZERVATA) {
                bara.marcheazaDisponibila();
                arboreBestFit.insert(bara);
            }
        }
        comanda.anuleaza();
        actualizeazaMaterialeDisponibile();
    }

    public CerereLaborator creeazaCerereLaborator(String descriere, Prioritate prioritate,
                                                  RolAngajat rolInitiator, TipTest tipTest,
                                                  LocalDate termenLimita, TipReferinta tipReferinta,
                                                  String idReferinta)
            throws DateInvalideException, ResursaInexistentaException {
        if (esteGol(descriere)) {
            throw new DateInvalideException("Descrierea cererii de laborator este obligatorie.");
        }
        if (prioritate == null || rolInitiator == null || tipTest == null) {
            throw new DateInvalideException("Prioritatea, rolul si tipul testului sunt obligatorii.");
        }
        if (termenLimita == null || termenLimita.isBefore(LocalDate.now())) {
            throw new DateInvalideException("Termenul limita nu poate fi anterior datei curente.");
        }
        if (tipReferinta == null || esteGol(idReferinta)) {
            throw new DateInvalideException("Referinta (tip si ID) este obligatorie.");
        }
        String idRef = idReferinta.trim();
        boolean exista = switch (tipReferinta) {
            case COMANDA -> comenzi.containsKey(idRef);
            case MASINARIE -> masinarii.containsKey(idRef);
        };
        if (!exista) {
            throw new ResursaInexistentaException(
                    "Entitatea referita (" + tipReferinta + " cu ID " + idRef + ") nu exista.");
        }

        CerereLaborator cerere = new CerereLaborator(
                String.format("CL-%03d", ++contorCereri),
                descriere.trim(), prioritate, rolInitiator, LocalDate.now(),
                tipTest, termenLimita, tipReferinta, idRef);
        solicitari.add(cerere);
        return cerere;
    }

    public CerereLaborator evalueazaCerere(String idCerere, VerdictEvaluare verdict, String observatii)
            throws ResursaInexistentaException, StareInvalidaException, DateInvalideException {
        if (esteGol(idCerere)) {
            throw new DateInvalideException("ID-ul cererii este obligatoriu.");
        }
        CerereLaborator cerere = gasesteCerere(idCerere.trim());
        if (!cerere.esteDeschisa()) {
            throw new StareInvalidaException("Cererea " + cerere.getId() + " a fost deja evaluata.");
        }
        if (verdict == null) {
            throw new DateInvalideException("Verdictul evaluarii este obligatoriu.");
        }
        String obs = observatii == null ? "" : observatii.trim();
        if (verdict == VerdictEvaluare.RESPINSA && obs.isEmpty()) {
            throw new DateInvalideException("Respingerea cererii necesita observatii.");
        }
        cerere.evalueaza(verdict, obs);
        return cerere;
    }

    private CerereLaborator gasesteCerere(String idCerere) throws ResursaInexistentaException {
        for (Solicitare solicitare : solicitari) {
            if (solicitare instanceof CerereLaborator cerere && cerere.getId().equals(idCerere)) {
                return cerere;
            }
        }
        throw new ResursaInexistentaException("Cererea de laborator cu ID " + idCerere + " nu exista.");
    }

    public TichetAsistenta creeazaTichetAsistenta(String idMasinarie, String descriere,
                                                  Prioritate prioritate, RolAngajat rolInitiator)
        throws  DateInvalideException, ResursaInexistentaException, StareInvalidaException {
        if (esteGol(descriere)) {
            throw new DateInvalideException("Descrierea problemei este obligatorie.");
        }
        if (prioritate == null || rolInitiator == null) {
            throw new DateInvalideException("Prioritatea si rolul initiatorului sunt obligatorii.");
        }
        if (esteGol(idMasinarie)) {
            throw new DateInvalideException("ID-ul masinariei este obligatoriu.");
        }
        Masinarie masinarie = masinarii.get(idMasinarie.trim());
        if(masinarie == null){
            throw new ResursaInexistentaException("Masinaria cu ID " + idMasinarie.trim() + " nu exista.");
        }
        String descCurata = descriere.trim();
        for(Solicitare solicitare : solicitari){
            if(solicitare instanceof TichetAsistenta tichet
                    && tichet.esteDeschisa()
                    && tichet.getMasinarie().getId().equals(masinarie.getId())
                    && tichet.getDescriere().equalsIgnoreCase(descCurata)) {
                throw new StareInvalidaException(
                        "Exista deja un tichet deschis pentru masinaria " + masinarie.getId()
                                + " si aceeasi problema.");
            }
        }
        TichetAsistenta tichet = new TichetAsistenta(
                String.format("TA-%03d", ++contorTichete),
                descCurata, prioritate, rolInitiator,LocalDate.now(), masinarie);
        solicitari.add(tichet);
        return tichet;
    }

    public TichetAsistenta actualizeazaTichet(String idTichet, StatusTichet status, String rezolutie)
            throws ResursaInexistentaException, DateInvalideException {
        if (esteGol(idTichet) || status == null) {
            throw new DateInvalideException("ID-ul tichetului si noul status sunt obligatorii.");
        }
        for (Solicitare solicitare : solicitari) {
            if (solicitare instanceof TichetAsistenta tichet && tichet.getId().equals(idTichet.trim())) {
                tichet.actualizeazaStatus(status, rezolutie == null ? "" : rezolutie.trim());
                return tichet;
            }
        }
        throw new ResursaInexistentaException("Tichetul cu ID " + idTichet.trim() + " nu exista.");
    }

    public List<Solicitare> filtreazaSolicitari(Prioritate prioritate) throws DateInvalideException {
        return filtreazaSolicitari(prioritate, null);
    }

    public List<Solicitare> filtreazaSolicitari(Prioritate prioritate, String statusText)
            throws DateInvalideException {
        String statusFiltru = esteGol(statusText) ? null : statusText.trim();
        if (statusFiltru != null && !esteStatusValid(statusFiltru)) {
            throw new DateInvalideException("Status de filtrare invalid: " + statusFiltru);
        }
        List<Solicitare> rezultat = new ArrayList<>();
        for (Solicitare solicitare : solicitari) {
            boolean potrivirePrioritate = prioritate == null || solicitare.getPrioritate() == prioritate;
            boolean potrivireStatus = statusFiltru == null
                    || solicitare.getStatusText().equalsIgnoreCase(statusFiltru);
            if (potrivirePrioritate && potrivireStatus) {
                rezultat.add(solicitare);
            }
        }
        rezultat.sort(Comparator.comparingInt(Solicitare::calculeazaScorUrgenta).reversed());
        return rezultat;
    }

    public List<TichetAsistenta> filtreazaTicheteDupaMasinarie(String idMasinarie)
            throws DateInvalideException, ResursaInexistentaException {
        if (esteGol(idMasinarie)) {
            throw new DateInvalideException("ID-ul masinariei este obligatoriu pentru filtrare.");
        }
        if (!masinarii.containsKey(idMasinarie.trim())) {
            throw new ResursaInexistentaException("Masinaria cu ID " + idMasinarie.trim() + " nu exista.");
        }
        List<TichetAsistenta> rezultat = new ArrayList<>();
        for (Solicitare solicitare : solicitari) {
            if (solicitare instanceof TichetAsistenta tichet
                    && tichet.getMasinarie().getId().equals(idMasinarie.trim())) {
                rezultat.add(tichet);
            }
        }
        rezultat.sort(Comparator.comparingInt(Solicitare::calculeazaScorUrgenta).reversed());
        return rezultat;
    }

    public List<String> executaAuditConformitate() {
        List<Inspectabil> entitati = new ArrayList<>();
        entitati.addAll(masinarii.values());
        entitati.addAll(bareStoc.values());
        List<String> neconformitati = new ArrayList<>();
        for (Inspectabil item : entitati) {
            if (!item.esteConform()) {
                neconformitati.add(item.genereazaRaportInspectie());
            }
        }
        return neconformitati;
    }

    public List<Masinarie> getToateMasinariile() {
        return Collections.unmodifiableList(new ArrayList<>(masinarii.values()));
    }

    public List<Comanda> getToateComenzile() {
        return Collections.unmodifiableList(new ArrayList<>(comenzi.values()));
    }

    public List<BaraSina> getToateBarele() {
        return Collections.unmodifiableList(new ArrayList<>(bareStoc.values()));
    }

    public List<BaraSina> getBareDisponibileSortate() {
        return Collections.unmodifiableList(arboreBestFit.inOrdine());
    }

    public List<Solicitare> getToateSolicitarile() {
        List<Solicitare> copie = new ArrayList<>(solicitari);
        copie.sort(Comparator.comparingInt(Solicitare::calculeazaScorUrgenta).reversed());
        return Collections.unmodifiableList(copie);
    }

    public Set<String> getMaterialeDisponibile() {
        return Collections.unmodifiableSet(materialeDisponibile);
    }

    public void incarcaDateDemo() {
        try {
            adaugaMasinarie(new Masinarie("M-01", "Freza CNC 1", StatusMasinarie.FUNCTIONALA, 8000, 0.02, 120));
            adaugaMasinarie(new Masinarie("M-02", "Debitator Laser", StatusMasinarie.DEFECTA, 12000, 0.01, 0));
            adaugaMasinarie(new Masinarie("M-03", "Masina Rectificat", StatusMasinarie.MENTENANTA, 6000, 0.005, 15));

            adaugaBaraStoc("B-001", "Otel C45", 2500);
            adaugaBaraStoc("B-002", "Otel C45", 1800);
            adaugaBaraStoc("B-003", "Otel C45", 1800);
            adaugaBaraStoc("B-004", "Otel Inox 304", 3000);
            adaugaBaraStoc("B-005", "Otel C45", 950);

            plaseazaComandaBestFit("AutoTech Cluj", 1000, 1);

            CerereLaborator cerere = creeazaCerereLaborator(
                    "Verificare duritate masinarie M-01",
                    Prioritate.CRITICA, RolAngajat.INGINER, TipTest.DURITATE,
                    LocalDate.now().plusDays(2), TipReferinta.MASINARIE, "M-01");
            creeazaCerereLaborator(
                    "Masurare toleranta comanda AutoTech",
                    Prioritate.MEDIE, RolAngajat.INGINER, TipTest.DIMENSIONAL,
                    LocalDate.now().plusDays(5), TipReferinta.COMANDA, "CMD-001");
            evalueazaCerere(cerere.getId(), VerdictEvaluare.APROBATA, "Valori in limitele standard.");

            creeazaTichetAsistenta("M-02", "Eroare senzor pozitionare axa X",
                    Prioritate.CRITICA, RolAngajat.OPERATOR);
        } catch (Exception e) {
            System.err.println("Eroare la incarcarea datelor demo: " + e.getMessage());
        }
    }

    private boolean esteStatusValid(String statusText) {
        for (StatusCerere status : StatusCerere.values()) {
            if (status.name().equalsIgnoreCase(statusText)) {
                return true;
            }
        }
        for (StatusTichet status : StatusTichet.values()) {
            if (status.name().equalsIgnoreCase(statusText)) {
                return true;
            }
        }
        return false;
    }


}
