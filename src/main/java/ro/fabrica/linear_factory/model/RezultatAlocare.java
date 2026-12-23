package ro.fabrica.linear_factory.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RezultatAlocare {
    private final List<BaraSina> bareFolosite;
    private final List<BaraSina> resturiRefolosibile;
    private final int materialConsumatMm;
    private final int deseuTotalMm;

    public RezultatAlocare(List<BaraSina> bareFolosite,
                           List<BaraSina> resturiRefolosibile,
                           int materialConsumatMm,
                           int deseuTotalMm) {
        this.bareFolosite = copie(bareFolosite);
        this.resturiRefolosibile = copie(resturiRefolosibile);
        this.materialConsumatMm = materialConsumatMm;
        this.deseuTotalMm = deseuTotalMm;
    }

    public List<BaraSina> getBareFolosite() {
        return bareFolosite;
    }

    public List<BaraSina> getResturiRefolosibile() {
        return resturiRefolosibile;
    }

    public int getMaterialConsumatMm() {
        return materialConsumatMm;
    }

    public int getDeseuTotalMm() {
        return deseuTotalMm;
    }

    private static List<BaraSina> copie(List<BaraSina> sursa) {
        if (sursa == null || sursa.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<>(sursa));
    }
}