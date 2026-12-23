package ro.fabrica.linear_factory.enums;

public enum Prioritate {
    SCAZUTA(10),
    MEDIE(25),
    CRITICA(50);


    private final int scorBaza;

    Prioritate(int scorBaza){
        this.scorBaza = scorBaza;
    }
    public int getScorBaza(){
        return scorBaza;
    }
}
