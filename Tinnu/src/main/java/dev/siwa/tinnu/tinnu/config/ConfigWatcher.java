package dev.siwa.tinnu.tinnu.config;

import dev.siwa.tinnu.tinnu.Tinnu;
import dev.siwa.tinnu.tinnu.synchro.SynchroniseurAstre;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public class ConfigWatcher implements Runnable {

    private final JavaPlugin plugin;
    private final Path dossierConfig;
    private WatchService watchService;

    private volatile boolean enCours = true;

    private static final long DEBOUNCE = 500;
    private long derniereModif = 0;

    private SynchroniseurAstre synchroniseur;

    public ConfigWatcher(JavaPlugin plugin, SynchroniseurAstre synchroniseur) {
        this.plugin = plugin;
        this.synchroniseur = synchroniseur;
        this.dossierConfig = plugin.getDataFolder().toPath();

        try {
            this.watchService = FileSystems.getDefault().newWatchService();
            dossierConfig.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY);
            plugin.getLogger().info("Surveillance automatique du fichier config.yml activée.");
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Erreur lors de la création du watcher : " + e.getMessage());
        }
    }

    @Override
    public void run() {

        while (enCours) {
            try {
                WatchKey key = watchService.poll(1, TimeUnit.SECONDS);
                if (key == null) continue;

                for (WatchEvent<?> evt : key.pollEvents()) {

                    if (evt.kind() == StandardWatchEventKinds.OVERFLOW) continue;
                    Path fichier = ((WatchEvent<Path>) evt).context();

                    if (!fichier.toString().equals("config.yml")) continue;

                    long now = System.currentTimeMillis();
                    if (now - derniereModif < DEBOUNCE) continue;
                    derniereModif = now;

                    Bukkit.getScheduler().runTask(plugin, () -> {
                        plugin.getLogger().info("Modification de config.yml détectée. Rechargement...");
                        plugin.reloadConfig();

                        TinnuConfig cfg = new TinnuConfig(plugin.getConfig());

                        synchroniseur.arreter();
                        synchroniseur = new SynchroniseurAstre(Tinnu.getInstance(), cfg);
                        synchroniseur.demarrer();

                        Tinnu.getInstance().setSynchroniseur(synchroniseur);
                    });
                }

                key.reset();

            } catch (InterruptedException e) {
                break;
            }
        }

        try {
            watchService.close();
        } catch (IOException ignored) {}
    }

    public void stop() {
        enCours = false;
    }
}
