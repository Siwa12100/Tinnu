package dev.siwa.tinnu.tinnu.synchro;

import java.time.LocalTime;

import org.bukkit.scheduler.BukkitTask;

import dev.siwa.tinnu.tinnu.Tinnu;
import dev.siwa.tinnu.tinnu.config.TinnuConfig;
import dev.siwa.tinnu.tinnu.monde.ControleurMonde;
import dev.siwa.tinnu.tinnu.temps.CycleJourNuit;
import dev.siwa.tinnu.tinnu.temps.Horloge;

public class SynchroniseurAstre {

    private final Tinnu plugin;
    private final TinnuConfig cfg;

    private final Horloge horloge = new Horloge();
    private final ControleurMonde controleur = new ControleurMonde();
    private final CycleJourNuit cycle;

    private BukkitTask tache;

    private long dernierTick = 0;
    private double progression = 0.0;
    private boolean estJour = true;

    public SynchroniseurAstre(Tinnu plugin, TinnuConfig cfg) {
        this.plugin = plugin;
        this.cfg = cfg;
        this.cycle = new CycleJourNuit(cfg.getLever(), cfg.getCoucher());
    }

    public void demarrer() {
        int periodeTicks = cfg.getFrequenceMaj() * 20;

        tache = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {

            LocalTime maintenant = horloge.maintenant();

            estJour = cycle.estJour(maintenant);

            int tickDepart = estJour ? cfg.getPosJour() : cfg.getPosNuit();

            long secDepuisDebut = cycle.secondesDepuisDebutCycle(maintenant);
            long dureeCycle = cycle.dureeCycleSecondes(maintenant);

            progression = (double) secDepuisDebut / dureeCycle;
            dernierTick = tickDepart + (long)(progression * 12000);

            cfg.getMondes().forEach(m -> controleur.appliquerTemps(m, dernierTick));

        }, 20L, periodeTicks);
    }

    public void arreter() {
        if (tache != null) tache.cancel();
    }

    public boolean estEnJour() { return estJour; }
    public double getProgression() { return progression; }
    public long getDernierTick() { return dernierTick; }
    public TinnuConfig getConfig() { return cfg; }
}
