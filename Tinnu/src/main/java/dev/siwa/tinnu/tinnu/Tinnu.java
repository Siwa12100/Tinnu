package dev.siwa.tinnu.tinnu;

import org.bukkit.plugin.java.JavaPlugin;

import dev.siwa.tinnu.tinnu.commands.CommandeTinnu;
import dev.siwa.tinnu.tinnu.config.ConfigWatcher;
import dev.siwa.tinnu.tinnu.config.TinnuConfig;
import dev.siwa.tinnu.tinnu.synchro.SynchroniseurAstre;

public final class Tinnu extends JavaPlugin {

    private static Tinnu instance;
    private SynchroniseurAstre synchroniseur;
    private Thread watcherThread;
    private ConfigWatcher watcher;

    @Override
    public void onEnable() {

        instance = this;

        saveDefaultConfig();
        TinnuConfig config = new TinnuConfig(getConfig());

        if (!config.isActif()) {
            getLogger().warning("Tinnu est désactivé dans la configuration.");
            return;
        }

        synchroniseur = new SynchroniseurAstre(this, config);
        synchroniseur.demarrer();

        watcher = new ConfigWatcher(this, synchroniseur);
        watcherThread = new Thread(watcher);
        watcherThread.start();

        var cmd = getCommand("tinnu");
        if (cmd == null) {
            getLogger().severe("La commande /tinnu n'a pas été chargée ! Vérifie plugin.yml");
        } else {
            cmd.setExecutor(new CommandeTinnu());
        }


        getLogger().info("Tinnu activé.");
    }

    @Override
    public void onDisable() {
        if (synchroniseur != null) synchroniseur.arreter();
        if (watcher != null) watcher.stop();
    }

    public static Tinnu getInstance() {
        return instance;
    }

    public SynchroniseurAstre getSynchroniseur() {
        return synchroniseur;
    }

    public void setSynchroniseur(SynchroniseurAstre s) {
        this.synchroniseur = s;
    }
}
