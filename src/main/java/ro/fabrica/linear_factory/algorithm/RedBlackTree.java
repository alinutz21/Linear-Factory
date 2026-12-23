package ro.fabrica.linear_factory.algorithm;

import ro.fabrica.linear_factory.model.BaraSina;

import java.util.ArrayList;
import java.util.List;

public class RedBlackTree {
    private static final boolean ROSU = true;
    private static final boolean NEGRU = false;

    private static class Nod {
        BaraSina bara;
        boolean culoare;
        Nod stanga;
        Nod dreapta;
        Nod parinte;

        Nod(){
            this.bara = null;
            this.culoare = NEGRU;
        }

        Nod(BaraSina bara, Nod nil){
            this.bara = bara;
            this.culoare = ROSU;
            this.stanga = nil;
            this.dreapta = nil;
            this.parinte = nil;
        }
    }
    private final Nod NIL;
    private Nod radacina;
    private int totalBare;

    public RedBlackTree(){
        this.NIL = new Nod();
        this.NIL.stanga = NIL;
        this.NIL.dreapta = NIL;
        this.NIL.parinte = NIL;
        this.radacina = NIL;
        this.totalBare = 0;
    }

    public int size(){
        return totalBare;
    }

    public void insert(BaraSina bara) {
        if (bara == null) {
            return;
        }
        Nod y = NIL;
        Nod x = radacina;
        while (x != NIL) {
            y = x;
            int cmp = compara(bara, x.bara);
            if (cmp == 0) {
                return;
            }
            x = cmp < 0 ? x.stanga : x.dreapta;
        }

        Nod z = new Nod(bara, NIL);
        z.parinte = y;
        if (y == NIL) {
            radacina = z;
        } else if (compara(z.bara, y.bara) < 0) {
            y.stanga = z;
        } else {
            y.dreapta = z;
        }
        totalBare++;
        reparaInserare(z);
    }

    public boolean remove(BaraSina bara) {
        if (bara == null) {
            return false;
        }
        Nod nod = cautaNod(bara);
        if (nod == NIL) {
            return false;
        }
        stergeNod(nod);
        totalBare--;
        return true;
    }

    public BaraSina findBestFit(int lungimeCeruta){
        if(lungimeCeruta <= 0){
            return null;
        }
        Nod curent = radacina;
        Nod candidat = NIL;
        //cea mai mica lungime care inca acopera cererea
        while(curent != NIL){
            if(curent.bara.getLungimeMm() >= lungimeCeruta){
                candidat = curent;
                curent = curent.stanga;
            }
            else {
                curent = curent.dreapta;
            }
        }
        return candidat == NIL ? null : candidat.bara;
    }

    public List<BaraSina> inOrdine(){
        List<BaraSina> rezultat = new ArrayList<>();
        inOrdineRecursiv(radacina,rezultat);
        return rezultat;
    }

    private void inOrdineRecursiv(Nod nod, List<BaraSina> rezultat) {
        if (nod == NIL) {
            return;
        }
        inOrdineRecursiv(nod.stanga, rezultat);
        rezultat.add(nod.bara);
        inOrdineRecursiv(nod.dreapta, rezultat);
    }

    private Nod cautaNod(BaraSina bara){
        Nod curent = radacina;
        while(curent != NIL){
            int cmp = compara(bara,curent.bara);
            if(cmp == 0){
                return curent;
            }
            curent = cmp < 0 ? curent.stanga : curent.dreapta;
        }
        return NIL;
    }
    
    // intai lungimea, la egalitate codul, ca doua bare de aceeasi lungime sa nu se calce
    private int compara(BaraSina a, BaraSina b){
        int cmp = Integer.compare(a.getLungimeMm(),b.getLungimeMm());
        if(cmp != 0){
            return cmp;
        }
        return a.getCod().compareTo(b.getCod());
    }
    
    private void rotatieStanga(Nod x) {
        if (x.dreapta != NIL) {
            Nod y = x.dreapta;
            x.dreapta = y.stanga;
            if (y.stanga != NIL) {
                y.stanga.parinte = x;
            }
            y.parinte = x.parinte;
            if (x.parinte == NIL) {
                radacina = y;
            } else if (x == x.parinte.stanga) {
                x.parinte.stanga = y;
            } else {
                x.parinte.dreapta = y;
            }
            y.stanga = x;
            x.parinte = y;
        }
    }

    private void rotatieDreapta(Nod x) {
        if (x.stanga != NIL) {
            Nod y = x.stanga;
            x.stanga = y.dreapta;
            if (y.dreapta != NIL) {
                y.dreapta.parinte = x;
            }
            y.parinte = x.parinte;
            if (x.parinte == NIL) {
                radacina = y;
            } else if (x == x.parinte.dreapta) {
                x.parinte.dreapta = y;
            } else {
                x.parinte.stanga = y;
            }
            y.dreapta = x;
            x.parinte = y;
        }
    }

    private void reparaInserare(Nod z) {
        while (z.parinte.culoare == ROSU) {
            if (z.parinte == z.parinte.parinte.stanga) {
                Nod unchi = z.parinte.parinte.dreapta;
                if (unchi.culoare == ROSU) {
                    z.parinte.culoare = NEGRU;
                    unchi.culoare = NEGRU;
                    z.parinte.parinte.culoare = ROSU;
                    z = z.parinte.parinte;
                } else {
                    if (z == z.parinte.dreapta) {
                        z = z.parinte;
                        rotatieStanga(z);
                    }
                    z.parinte.culoare = NEGRU;
                    z.parinte.parinte.culoare = ROSU;
                    rotatieDreapta(z.parinte.parinte);
                }
            } else {
                Nod unchi = z.parinte.parinte.stanga;
                if (unchi.culoare == ROSU) {
                    z.parinte.culoare = NEGRU;
                    unchi.culoare = NEGRU;
                    z.parinte.parinte.culoare = ROSU;
                    z = z.parinte.parinte;
                } else {
                    if (z == z.parinte.stanga) {
                        z = z.parinte;
                        rotatieDreapta(z);
                    }
                    z.parinte.culoare = NEGRU;
                    z.parinte.parinte.culoare = ROSU;
                    rotatieStanga(z.parinte.parinte);
                }
            }
        }
        radacina.culoare = NEGRU;
    }

    private void transplanteaza(Nod u, Nod v) {
        if (u.parinte == NIL) {
            radacina = v;
        } else if (u == u.parinte.stanga) {
            u.parinte.stanga = v;
        } else {
            u.parinte.dreapta = v;
        }
        v.parinte = u.parinte;
    }

    private Nod minim(Nod nod) {
        while (nod.stanga != NIL) {
            nod = nod.stanga;
        }
        return nod;
    }

    private void stergeNod(Nod z) {
        Nod y = z;
        boolean culoareOriginalaY = y.culoare;
        Nod x;

        if (z.stanga == NIL) {
            x = z.dreapta;
            transplanteaza(z, z.dreapta);
        } else if (z.dreapta == NIL) {
            x = z.stanga;
            transplanteaza(z, z.stanga);
        } else {
            y = minim(z.dreapta);
            culoareOriginalaY = y.culoare;
            x = y.dreapta;
            if (y.parinte == z) {
                x.parinte = y;
            } else {
                transplanteaza(y, y.dreapta);
                y.dreapta = z.dreapta;
                y.dreapta.parinte = y;
            }
            transplanteaza(z, y);
            y.stanga = z.stanga;
            y.stanga.parinte = y;
            y.culoare = z.culoare;
        }

        if (culoareOriginalaY == NEGRU) {
            reparaStergere(x);
        }
        NIL.parinte = NIL;
    }

    private void reparaStergere(Nod x) {
        while (x != radacina && x.culoare == NEGRU) {
            if (x == x.parinte.stanga) {
                Nod frate = x.parinte.dreapta;
                if (frate.culoare == ROSU) {
                    frate.culoare = NEGRU;
                    x.parinte.culoare = ROSU;
                    rotatieStanga(x.parinte);
                    frate = x.parinte.dreapta;
                }
                if (frate.stanga.culoare == NEGRU && frate.dreapta.culoare == NEGRU) {
                    frate.culoare = ROSU;
                    x = x.parinte;
                } else {
                    if (frate.dreapta.culoare == NEGRU) {
                        frate.stanga.culoare = NEGRU;
                        frate.culoare = ROSU;
                        rotatieDreapta(frate);
                        frate = x.parinte.dreapta;
                    }
                    frate.culoare = x.parinte.culoare;
                    x.parinte.culoare = NEGRU;
                    frate.dreapta.culoare = NEGRU;
                    rotatieStanga(x.parinte);
                    x = radacina;
                }
            } else {
                Nod frate = x.parinte.stanga;
                if (frate.culoare == ROSU) {
                    frate.culoare = NEGRU;
                    x.parinte.culoare = ROSU;
                    rotatieDreapta(x.parinte);
                    frate = x.parinte.stanga;
                }
                if (frate.dreapta.culoare == NEGRU && frate.stanga.culoare == NEGRU) {
                    frate.culoare = ROSU;
                    x = x.parinte;
                } else {
                    if (frate.stanga.culoare == NEGRU) {
                        frate.dreapta.culoare = NEGRU;
                        frate.culoare = ROSU;
                        rotatieStanga(frate);
                        frate = x.parinte.stanga;
                    }
                    frate.culoare = x.parinte.culoare;
                    x.parinte.culoare = NEGRU;
                    frate.stanga.culoare = NEGRU;
                    rotatieDreapta(x.parinte);
                    x = radacina;
                }
            }
        }
        x.culoare = NEGRU;
    }
}
