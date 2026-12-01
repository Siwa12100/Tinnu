package dev.siwa.tinnu.tinnu.config;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;

public class TinnuConfig {

    private final boolean actif;
    private final LocalTime lever;
    private final LocalTime coucher;
    private final int posJour;
    private final int posNuit;
    private final int frequenceMaj;
    private final List<World> mondes;

    public TinnuConfig(FileConfiguration cfg) {

        this.actif = cfg.getBoolean("plugin-actif", true);

        this.lever = LocalTime.parse(cfg.getString("heure-lever-soleil", "06:00"));
        this.coucher = LocalTime.parse(cfg.getString("heure-coucher-soleil", "18:00"));

        this.posJour = cfg.getInt("position-soleil-jour", 22570);
        this.posNuit = cfg.getInt("position-soleil-nuit", 13200);

        this.frequenceMaj = cfg.getInt("frequence-mise-a-jour", 5);

        this.mondes = cfg.getStringList("mondes").stream()
                .map(Bukkit::getWorld)
                .filter(w -> w != null)
                .collect(Collectors.toList());
    }

    public boolean isActif() { return actif; }
    public LocalTime getLever() { return lever; }
    public LocalTime getCoucher() { return coucher; }
    public int getPosJour() { return posJour; }
    public int getPosNuit() { return posNuit; }
    public int getFrequenceMaj() { return frequenceMaj; }
    public List<World> getMondes() { return mondes; }
}
