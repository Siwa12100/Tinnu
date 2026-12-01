package dev.siwa.tinnu.tinnu.commands;

import dev.siwa.tinnu.tinnu.Tinnu;
import dev.siwa.tinnu.tinnu.synchro.SynchroniseurAstre;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class CommandeTinnu implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        SynchroniseurAstre sync = Tinnu.getInstance().getSynchroniseur();

        sender.sendMessage("§e===== Informations Tinnu =====");
        sender.sendMessage("§fActif : §a" + sync.getConfig().isActif());
        sender.sendMessage("§fLever : §a" + sync.getConfig().getLever());
        sender.sendMessage("§fCoucher : §a" + sync.getConfig().getCoucher());
        sender.sendMessage("§fPosition jour : §a" + sync.getConfig().getPosJour());
        sender.sendMessage("§fPosition nuit : §a" + sync.getConfig().getPosNuit());
        sender.sendMessage("§fFréquence : §a" + sync.getConfig().getFrequenceMaj() + " sec");
        sender.sendMessage("");

        sender.sendMessage("§e----- États -----");
        sender.sendMessage("§fCycle actuel : §a" + (sync.estEnJour() ? "Jour" : "Nuit"));
        sender.sendMessage("§fProgression : §a" + (int)(sync.getProgression()*100) + "%");
        sender.sendMessage("§fTick envoyé : §a" + sync.getDernierTick());
        sender.sendMessage("");

        sender.sendMessage("§e----- Mondes -----");
        sync.getConfig().getMondes().forEach(m -> 
            sender.sendMessage("§7 - §a" + m.getName())
        );

        return true;
    }
}
