package ro.fabrica.linear_factory.model;

import ro.fabrica.linear_factory.enums.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class CerereLaborator extends Solicitare{
    private TipTest tipTest;
    private LocalDate termenLimita;
    private TipReferinta tipReferinta;
    private String idReferinta;
    private StatusCerere status;
    private VerdictEvaluare verdict;
    private String observatii;

    public CerereLaborator(String id, String descriere, Prioritate prioritate, RolAngajat rolAngajat, LocalDate dataCrearii, TipTest tipTest, LocalDate termenLimita, TipReferinta tipReferinta, String idReferinta) {
        super(id, descriere, prioritate, rolAngajat, dataCrearii);
        this.tipTest = tipTest;
        this.termenLimita = termenLimita;
        this.tipReferinta = tipReferinta;
        this.idReferinta = idReferinta;
        this.status = StatusCerere.DESCHISA;
        this.verdict = null;
        this.observatii = "";
    }

    public void evalueaza(VerdictEvaluare verdict, String observatii) {
        this.verdict = verdict;
        this.observatii = observatii == null ? "" : observatii;
        this.status = verdict == VerdictEvaluare.APROBATA ? StatusCerere.APROBATA : StatusCerere.RESPINSA;
    }

    @Override
    public String getStatusText() {
        return status.name();
    }

    @Override
    public boolean esteDeschisa() {
        return status == StatusCerere.DESCHISA;
    }

    @Override
    public int calculeazaScorUrgenta() {
        if(!esteDeschisa())
            return 0;
        int scor = getPrioritate().getScorBaza();
        long zileRamase = ChronoUnit.DAYS.between(LocalDate.now(),termenLimita);
        if(zileRamase < 0){
            scor += 50;
        }
        else if(zileRamase <= 2){
            scor+=25;
        }
        else if(zileRamase <= 5){
            scor+=10;
        }
        return scor;
    }

    public TipTest getTipTest() {
        return tipTest;
    }

    public LocalDate getTermenLimita() {
        return termenLimita;
    }

    public TipReferinta getTipReferinta() {
        return tipReferinta;
    }

    public String getIdReferinta() {
        return idReferinta;
    }

    public StatusCerere getStatus() {
        return status;
    }

    public VerdictEvaluare getVerdict() {
        return verdict;
    }

    public String getObservatii() {
        return observatii;
    }
}
