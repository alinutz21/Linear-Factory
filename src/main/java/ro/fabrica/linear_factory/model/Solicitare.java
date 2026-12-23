package ro.fabrica.linear_factory.model;

import ro.fabrica.linear_factory.enums.Prioritate;
import ro.fabrica.linear_factory.enums.RolAngajat;

import java.time.LocalDate;

public abstract class Solicitare {
    private final String id;
    private String descriere;
    private Prioritate prioritate;
    private RolAngajat rolAngajat;
    private LocalDate dataCrearii;

    public Solicitare(String id, String descriere, Prioritate prioritate, RolAngajat rolAngajat, LocalDate dataCrearii) {
        this.id = id;
        this.descriere = descriere;
        this.prioritate = prioritate;
        this.rolAngajat = rolAngajat;
        this.dataCrearii = dataCrearii;
    }

    public abstract String getStatusText();

    public abstract boolean esteDeschisa();

    public abstract int calculeazaScorUrgenta();

    public String getId() {
        return id;
    }

    public String getDescriere() {
        return descriere;
    }

    public Prioritate getPrioritate() {
        return prioritate;
    }

    public RolAngajat getRolAngajat() {
        return rolAngajat;
    }

    public LocalDate getDataCrearii() {
        return dataCrearii;
    }
}
