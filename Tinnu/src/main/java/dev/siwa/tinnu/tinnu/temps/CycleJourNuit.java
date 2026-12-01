package dev.siwa.tinnu.tinnu.temps;

import java.time.Duration;
import java.time.LocalTime;

public class CycleJourNuit {

    private final LocalTime lever;
    private final LocalTime coucher;

    public CycleJourNuit(LocalTime lever, LocalTime coucher) {
        this.lever = lever;
        this.coucher = coucher;
    }

    public boolean estJour(LocalTime t) {
        return !t.isBefore(lever) && t.isBefore(coucher);
    }

    public boolean estNuit(LocalTime t) {
        return !estJour(t);
    }

    public long secondesDepuisDebutCycle(LocalTime t) {
        if (estJour(t)) {
            return Duration.between(lever, t).getSeconds();
        }
        // Nuit : commence au coucher
        return Duration.between(coucher, t).getSeconds();
    }

    public long dureeCycleSecondes(LocalTime t) {
        if (estJour(t)) {
            return Duration.between(lever, coucher).getSeconds();
        }
        // Durée nuit = coucher → lever (lendemain)
        return Duration.between(coucher, lever.plusHours(24)).getSeconds();
    }
}
