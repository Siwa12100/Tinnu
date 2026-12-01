package dev.siwa.tinnu.tinnu.monde;

import org.bukkit.World;

public class ControleurMonde {

    public void appliquerTemps(World monde, long tick) {
        monde.setTime(tick % 24000);
    }
}
