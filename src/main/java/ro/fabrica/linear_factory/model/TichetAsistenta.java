package ro.fabrica.linear_factory.model;

import ro.fabrica.linear_factory.enums.Prioritate;
import ro.fabrica.linear_factory.enums.RolAngajat;
import ro.fabrica.linear_factory.enums.StatusMasinarie;
import ro.fabrica.linear_factory.enums.StatusTichet;

import java.time.LocalDate;

public class TichetAsistenta extends Solicitare {
    private Masinarie masinarie;
    private StatusTichet status;
    private String rezolutie;

    public TichetAsistenta(String id, String descriere, Prioritate prioritate,
                           RolAngajat rolInitiator, LocalDate dataCrearii, Masinarie masinarie) {
        super(id, descriere, prioritate, rolInitiator, dataCrearii);
        this.masinarie = masinarie;
        this.status = StatusTichet.DESCHIS;
        this.rezolutie = "";
    }

    public void actualizeazaStatus(StatusTichet status, String rezolutie) {
        this.status = status;
        this.rezolutie = rezolutie == null ? "" : rezolutie;
    }

    @Override
    public String getStatusText() {
        return status.name();
    }

    @Override
    public boolean esteDeschisa() {
        return status == StatusTichet.DESCHIS || status == StatusTichet.IN_LUCRU;
    }

    @Override
    public int calculeazaScorUrgenta() {
        if (status == StatusTichet.REZOLVAT) {
            return 0;
        }
        int scor = getPrioritate().getScorBaza();
        if (masinarie.getStatus() == StatusMasinarie.DEFECTA) {
            scor += 50;
        }
        return scor;
    }

    public Masinarie getMasinarie() {
        return masinarie;
    }

    public StatusTichet getStatus() {
        return status;
    }

    public String getRezolutie() {
        return rezolutie;
    }
}