package fr.akiramc.velocity.maintenance;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.CommandHandler;
import fr.akiramc.velocity.maintenance.commands.MaintenanceCommand;
import fr.akiramc.velocity.util.CC;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class MaintenanceHandler {
    private final VelocityEngine velocityEngine;

    private MaintenanceType maintenanceType = MaintenanceType.SECURITY;
    private Rank rank;

    private final List<String> whitelist = new ArrayList<>();

    private int maxPlayers = 150;

    public MaintenanceHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        this.rank = velocityEngine.getClientAPI().getRankHandler().getRank("bypass");

        CommandHandler commandHandler = velocityEngine.getCommandHandler();
        commandHandler.registerCommandWithSubCommands(new MaintenanceCommand(velocityEngine));
    }

    public Component getMaintenanceMessage() {
        List<String> message = List.of(
                "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+",
                "§f",
                "§6§lAKIRA §7▎ §cMaintenance",
                "§f",
                "§f[§c?§f] §fLe serveur est actuellement en §cmaintenance",
                "§f[§9☰§f] §fRejoignez sur §9Discord §7(§bdiscord.gg/akiramc§7)",
                "§f",
                "§f§m+-------§c§m-------§4§m--------------§c§m-------§f§m-------+"
        );

        return CC.parseText(String.join("\n", message.toArray(new String[0])));
    }

    public Component getLinkMessage(int code) {
        List<String> message = List.of(
                "§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+",
                "§f",
                "§6§lAKIRA §7▎ §eLink code",
                "§f",
                "§f[§6?§f] §fCode: §6" + code,
                "§f",
                "§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+"
        );

        return CC.parseText(String.join("\n", message.toArray(new String[0])));
    }

    public Component getServerFullMessage() {
        List<String> message = List.of(
                "§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+",
                " ",
                "§6§lAKIRA §7▎ §eServeur Plein",
                " ",
                "§f[§6⭐§f] §fAchetez un §egrade§f pour être §bprioritaire",
                "§f[§6☰§f] §ehttps://store.akiramc.fr",
                " ",
                "§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+"
        );

        return CC.parseText(String.join("\n", message.toArray(new String[0])));
    }

    public Component getVersionMessage(String minVersion, String maxVersion) {
        List<String> message = List.of(
                "§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+",
                "§e",
                "§6§lAKIRA §7▎ §eCompatibilité",
                "§e",
                "§f[§a?§f] §fTa version n'est pas §ecomptatible",
                "§f[§6☰§f] §fLe serveur supporte la §6" + minVersion + " §fà la §6" + maxVersion,
                "§e",
                "§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+"
        );

        return CC.parseText(String.join("\n", message.toArray(new String[0])));
    }

    public void updateOnlinePlayers() {
        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(allPlayer.getUniqueId());
            if (profile == null) {
                allPlayer.disconnect(getMaintenanceMessage());
                continue;
            }

            if (maintenanceType == MaintenanceType.SECURITY && !profile.getRanks().hasPermission(999)) {
                allPlayer.disconnect(getMaintenanceMessage());
                continue;
            }

            if (whitelist.contains(allPlayer.getUsername().toLowerCase())) {
                continue;
            }

            if (!profile.getRanks().hasPermission(rank.getWeight())) {
                allPlayer.disconnect(getMaintenanceMessage());
            }
        }
    }
}
