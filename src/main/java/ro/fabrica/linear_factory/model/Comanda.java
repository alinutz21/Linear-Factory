package ro.fabrica.linear_factory.model;

import ro.fabrica.linear_factory.enums.StatusComanda;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Comanda {
    private final String id;
    private String numeClient;
    private int lungimeMm;
    private int cantitate;
    private final LocalDate dataCrearii;
    private StatusComanda status;
    private final List<String> coduriBareAlocate;
    private RezultatAlocare rezultatAlocare;

    public Comanda(String id, String numeClient, int lungimeMm, int cantitate, LocalDate dataCrearii) {
        this.id = id;
        this.numeClient = numeClient;
        this.lungimeMm = lungimeMm;
        this.cantitate = cantitate;
        this.dataCrearii = dataCrearii;
        this.status = StatusComanda.ACTIVA;
        this.coduriBareAlocate = new ArrayList<>();
        this.rezultatAlocare = null;
    }

    public boolean esteActiva(){
        return status == StatusComanda.ACTIVA;
    }

    public void finalizeaza(){
        this.status = StatusComanda.FINALIZATA;
    }

    public void anuleaza(){
        this.status = StatusComanda.ANULATA;
    }

    public void adaugaCodBaraAlocata(String cod){
        if(cod != null && !cod.isBlank() && !coduriBareAlocate.contains(cod)){
            coduriBareAlocate.add(cod);
        }
    }

    public void setRezultatAlocare(RezultatAlocare rezultatAlocare){
        this.rezultatAlocare = rezultatAlocare;
    }

    public String getId() {
        return id;
    }

    public String getNumeClient() {
        return numeClient;
    }

    public int getLungimeMm() {
        return lungimeMm;
    }

    public int getCantitate() {
        return cantitate;
    }

    public LocalDate getDataCrearii() {
        return dataCrearii;
    }

    public StatusComanda getStatus() {
        return status;
    }

    public List<String> getCoduriBareAlocate() {
        return Collections.unmodifiableList(coduriBareAlocate);
    }

    public RezultatAlocare getRezultatAlocare() {
        return rezultatAlocare;
    }
}
