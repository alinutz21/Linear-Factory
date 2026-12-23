package ro.fabrica.linear_factory.model;

import ro.fabrica.linear_factory.enums.StatusMasinarie;
import ro.fabrica.linear_factory.interfaces.Inspectabil;

public class Masinarie implements Inspectabil {
    private final String id;
    private String nume;
    private StatusMasinarie status;
    private double vitezaMaxima;
    private double toleranta;
    private int orePanaLaCalibrare;

    public Masinarie(String id, String nume, StatusMasinarie status, double vitezaMaxima, double toleranta, int orePanaLaCalibrare) {
        this.id = id;
        this.nume = nume;
        this.status = status;
        this.vitezaMaxima = vitezaMaxima;
        this.toleranta = toleranta;
        this.orePanaLaCalibrare = orePanaLaCalibrare;
    }

    @Override
    public boolean esteConform() {
        return status == StatusMasinarie.FUNCTIONALA && orePanaLaCalibrare > 0;
    }

    @Override
    public String genereazaRaportInspectie() {
        return "Masinaria " + nume + " (" + id + ") are statusul " + status
                + " si " + orePanaLaCalibrare + " ore pana la calibrare.";
    }

    public String getId() {
        return id;
    }

    public String getNume() {
        return nume;
    }

    public StatusMasinarie getStatus() {
        return status;
    }

    public double getVitezaMaxima() {
        return vitezaMaxima;
    }

    public double getToleranta() {
        return toleranta;
    }

    public int getOrePanaLaCalibrare() {
        return orePanaLaCalibrare;
    }
}
