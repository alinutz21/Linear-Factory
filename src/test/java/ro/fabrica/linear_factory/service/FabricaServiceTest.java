package ro.fabrica.linear_factory.service;

import org.junit.jupiter.api.Test;
import ro.fabrica.linear_factory.algoritm.RedBlackTree;
import ro.fabrica.linear_factory.enums.Prioritate;
import ro.fabrica.linear_factory.enums.RolAngajat;
import ro.fabrica.linear_factory.enums.StatusBara;
import ro.fabrica.linear_factory.enums.StatusMasinarie;
import ro.fabrica.linear_factory.enums.StatusTichet;
import ro.fabrica.linear_factory.enums.TipReferinta;
import ro.fabrica.linear_factory.enums.TipTest;
import ro.fabrica.linear_factory.enums.VerdictEvaluare;
import ro.fabrica.linear_factory.exceptii.DateInvalideException;
import ro.fabrica.linear_factory.exceptii.StareInvalidaException;
import ro.fabrica.linear_factory.exceptii.StocInsuficientException;
import ro.fabrica.linear_factory.model.BaraSina;
import ro.fabrica.linear_factory.model.Comanda;
import ro.fabrica.linear_factory.model.Masinarie;
import ro.fabrica.linear_factory.model.Solicitare;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FabricaServiceTest {

    @Test
    void bestFitAlegeCeaMaiMicaBaraSuficientaSiPastreazaLungimea() throws Exception {
        FabricaService service = new FabricaService();
        service.adaugaBaraStoc("B-LUNG", "Otel", 2500);
        service.adaugaBaraStoc("B-SCURT", "Otel", 1200);

        Comanda comanda = service.plaseazaComandaBestFit("Client", 1000, 1);

        assertEquals("B-SCURT", comanda.getCoduriBareAlocate().get(0));
        BaraSina sursa = gaseste(service, "B-SCURT");
        BaraSina rest = gaseste(service, "REST-001");
        assertEquals(StatusBara.REZERVATA, sursa.getStatus());
        assertEquals(1200, sursa.getLungimeMm());
        assertEquals(200, rest.getLungimeMm());
        assertEquals(1000, comanda.getRezultatAlocare().getMaterialConsumatMm());
    }

    @Test
    void stoculInsuficientNuLasaResturiFantoma() throws Exception {
        FabricaService service = new FabricaService();
        service.adaugaBaraStoc("B-1", "Otel", 2500);

        assertThrows(StocInsuficientException.class,
                () -> service.plaseazaComandaBestFit("Client", 1000, 3));

        assertTrue(service.getToateComenzile().isEmpty());
        assertEquals(1, service.getBareDisponibileSortate().size());
        assertEquals(2500, gaseste(service, "B-1").getLungimeMm());
        assertEquals(StatusBara.DISPONIBILA, gaseste(service, "B-1").getStatus());
        assertEquals(1, service.getToateBarele().size());
    }

    @Test
    void anulareRedaBaraOriginalaSiStergeRestul() throws Exception {
        FabricaService service = new FabricaService();
        service.adaugaBaraStoc("B-1", "Otel", 2500);
        Comanda comanda = service.plaseazaComandaBestFit("Client", 1000, 2);

        assertEquals(StatusBara.REZERVATA, gaseste(service, "B-1").getStatus());
        assertEquals(2500, gaseste(service, "B-1").getLungimeMm());

        service.anuleazaComanda(comanda.getId());

        assertEquals(1, service.getToateBarele().size());
        assertEquals(2500, gaseste(service, "B-1").getLungimeMm());
        assertEquals(StatusBara.DISPONIBILA, gaseste(service, "B-1").getStatus());
        assertEquals(1, service.getBareDisponibileSortate().size());
    }

    @Test
    void baraRezervataNuSeSterge() throws Exception {
        FabricaService service = new FabricaService();
        service.adaugaBaraStoc("B-1", "Otel", 1500);
        service.plaseazaComandaBestFit("Client", 1000, 1);

        assertThrows(StareInvalidaException.class, () -> service.stergeBaraStoc("B-1"));
        assertEquals(StatusBara.REZERVATA, gaseste(service, "B-1").getStatus());
    }

    @Test
    void respingereaCereriiCereObservatii() throws Exception {
        FabricaService service = new FabricaService();
        service.adaugaMasinarie(new Masinarie("M-01", "Freza", StatusMasinarie.FUNCTIONALA, 1000, 0.1, 10));
        var cerere = service.creeazaCerereLaborator(
                "Duritate", Prioritate.MEDIE, RolAngajat.INGINER, TipTest.DURITATE,
                LocalDate.now().plusDays(3), TipReferinta.MASINARIE, "M-01");

        assertThrows(DateInvalideException.class,
                () -> service.evalueazaCerere(cerere.getId(), VerdictEvaluare.RESPINSA, "  "));
        assertTrue(cerere.esteDeschisa());
    }

    @Test
    void tichetulDuplicatEsteBlocat() throws Exception {
        FabricaService service = new FabricaService();
        service.adaugaMasinarie(new Masinarie("M-01", "Freza", StatusMasinarie.FUNCTIONALA, 1000, 0.1, 10));
        service.creeazaTichetAsistenta("M-01", "Vibratii", Prioritate.MEDIE, RolAngajat.OPERATOR);

        assertThrows(StareInvalidaException.class,
                () -> service.creeazaTichetAsistenta("M-01", "Vibratii", Prioritate.CRITICA, RolAngajat.TEHNICIAN));
        assertEquals(1, service.getToateSolicitarile().size());
    }

    @Test
    void filtrareaSupraincarcataSorteazaDupaScor() throws Exception {
        FabricaService service = new FabricaService();
        service.adaugaMasinarie(new Masinarie("M-01", "Freza", StatusMasinarie.DEFECTA, 1000, 0.1, 0));
        service.creeazaTichetAsistenta("M-01", "Oprire", Prioritate.CRITICA, RolAngajat.OPERATOR);
        service.creeazaCerereLaborator(
                "Uzura", Prioritate.SCAZUTA, RolAngajat.INGINER, TipTest.UZURA,
                LocalDate.now().plusDays(10), TipReferinta.MASINARIE, "M-01");

        List<Solicitare> doarCritice = service.filtreazaSolicitari(Prioritate.CRITICA);
        assertEquals(1, doarCritice.size());
        assertEquals("TA-001", doarCritice.get(0).getId());

        List<Solicitare> deschise = service.filtreazaSolicitari(null, "DESCHIS");
        assertEquals(1, deschise.size());
        assertEquals(StatusTichet.DESCHIS.name(), deschise.get(0).getStatusText());
    }

    @Test
    void arboreleTineBareDeAceeasiLungimeSiGasesteBestFit() {
        RedBlackTree arbore = new RedBlackTree();
        BaraSina a = new BaraSina("B-A", "Otel", 1800, StatusBara.DISPONIBILA);
        BaraSina b = new BaraSina("B-B", "Otel", 1800, StatusBara.DISPONIBILA);
        BaraSina c = new BaraSina("B-C", "Otel", 950, StatusBara.DISPONIBILA);
        arbore.insert(a);
        arbore.insert(b);
        arbore.insert(c);

        assertEquals(3, arbore.size());
        assertEquals("B-A", arbore.findBestFit(1000).getCod());
        assertNull(arbore.findBestFit(2000));
        assertEquals(List.of("B-C", "B-A", "B-B"),
                arbore.inOrdine().stream().map(BaraSina::getCod).toList());

        assertTrue(arbore.remove(a));
        assertEquals("B-B", arbore.findBestFit(1000).getCod());
    }

    private static BaraSina gaseste(FabricaService service, String cod) {
        return service.getToateBarele().stream()
                .filter(bara -> bara.getCod().equals(cod))
                .findFirst()
                .orElseThrow();
    }
}
