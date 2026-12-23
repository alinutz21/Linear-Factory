package ro.fabrica.linear_factory.model;

import ro.fabrica.linear_factory.enums.StatusBara;
import ro.fabrica.linear_factory.interfaces.Inspectabil;

import java.util.Objects;


public class BaraSina implements Inspectabil {
    public static final int LUNGIMEA_MINIMA_REFOLOSIBILA = 200;

    private final String cod;
    private String material;
    private int lungimeMm;
    private StatusBara status;

    public BaraSina(String cod, String material, int lungimeMm, StatusBara status) {
        this.cod = cod;
        this.material = material;
        this.lungimeMm = lungimeMm;
        this.status = status;
    }

    public void marcheazaRezervata(){
        this.status = StatusBara.REZERVATA;
    }

    public void marcheazaDisponibila(){
        this.status = StatusBara.DISPONIBILA;
    }

    @Override
    public boolean esteConform() {
        return lungimeMm >= LUNGIMEA_MINIMA_REFOLOSIBILA;
    }

    @Override
    public String genereazaRaportInspectie() {
        return "Bara " + cod + " (" + material + ", " + lungimeMm + " mm) este sub lungimea minima refolosibila.";
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        BaraSina baraSina = (BaraSina) object;
        return Objects.equals(getCod(), baraSina.getCod());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getCod());
    }

    public String getCod() {
        return cod;
    }

    public String getMaterial() {
        return material;
    }

    public int getLungimeMm() {
        return lungimeMm;
    }

    public StatusBara getStatus() {
        return status;
    }
}
