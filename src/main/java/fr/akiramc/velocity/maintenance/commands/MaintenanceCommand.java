package fr.akiramc.velocity.maintenance.commands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import fr.akiramc.velocity.maintenance.MaintenanceHandler;
import fr.akiramc.velocity.maintenance.MaintenanceType;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;

@RequiredArgsConstructor
@MainCommand(names = "maintenance", helpCommand = "help", displayName = "Maintenance")
public class MaintenanceCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "info", weight = RankWeight.ADMIN)
    public void viewInfo(CommandSource sender) {
        MaintenanceHandler maintenanceHandler = velocityEngine.getMaintenanceHandler();

        sender.sendMessage(CC.parseText("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+"));
        sender.sendMessage(Component.empty());
        sender.sendMessage(CC.parseText(" §8» §6§lStatus de Maintenance"));
        sender.sendMessage(Component.empty());
        sender.sendMessage(CC.parseText("  §7■ §eSécurité: " + (maintenanceHandler.getMaintenanceType() ==
                MaintenanceType.SECURITY ? "§aOui" : "§cNon")));
        sender.sendMessage(CC.parseText("  §7■ §eGrade: " + (maintenanceHandler.getRank().getName())));
        sender.sendMessage(Component.empty());
        sender.sendMessage(CC.parseText("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+"));
    }

    @SubCommand(names = "updateplayers", description = "Rafraîchir les joueurs", weight = RankWeight.ADMIN)
    public void updatePlayers(CommandSource source) {
        MaintenanceHandler maintenanceHandler = velocityEngine.getMaintenanceHandler();

        maintenanceHandler.updateOnlinePlayers();
        source.sendMessage(CC.prefix("Les joueurs §een ligne§f ont bien été §bmis à jours§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "set", description = "Définir le grade de maintenance", weight = RankWeight.ADMIN)
    public void setRank(CommandSource source, @Param(name = "rank") Rank rank) {
        MaintenanceHandler maintenanceHandler = velocityEngine.getMaintenanceHandler();

        source.sendMessage(CC.prefix("Seuls les joueurs ayant le grade " + rank.getName() + " §fpeuvent se §aconnecter§f au serveur.", CC.AKIRA_PREFIX));
        maintenanceHandler.setRank(rank);
    }

    @SubCommand(names = "setmaxplayers", description = "Définir le nombre de joueurs", weight = RankWeight.ADMIN)
    public void setMaxPlayers(CommandSource source, @Param(name = "maxPlayers") int maxPlayers) {
        MaintenanceHandler maintenanceHandler = velocityEngine.getMaintenanceHandler();

        source.sendMessage(CC.prefix("Le nombre maximum de joueurs a été défini à §b" + maxPlayers + "§f.", CC.AKIRA_PREFIX));
        maintenanceHandler.setMaxPlayers(maxPlayers);
    }

    @SubCommand(names = "togglesecurity", description = "Toggle le mode sécurité", weight = RankWeight.ADMIN)
    public void toggleSecurity(CommandSource source) {
        MaintenanceHandler maintenanceHandler = velocityEngine.getMaintenanceHandler();

        if (maintenanceHandler.getMaintenanceType() == MaintenanceType.SECURITY) {
            maintenanceHandler.setMaintenanceType(MaintenanceType.RANK);
            source.sendMessage(CC.prefix("§fLe mode §csécurité§f a été §cdésactivée§f.", CC.AKIRA_PREFIX));
        } else {
            maintenanceHandler.setMaintenanceType(MaintenanceType.SECURITY);
            source.sendMessage(CC.prefix("§fLe mode §csécurité§f a été §aactivé§f.", CC.AKIRA_PREFIX));

            maintenanceHandler.updateOnlinePlayers();
        }
    }

    @SubCommand(names = "whitelist", description = "Whitelist un joueur")
    public void whitelist(CommandSource source, @Param(name = "player") String player) {
        MaintenanceHandler maintenanceHandler = velocityEngine.getMaintenanceHandler();
        if (source instanceof Player sender) {
            Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(sender.getUniqueId());
            if (!profile.getRanks().hasPermission(RankWeight.ADMIN) && profile.getRanks().getActiveGrants().stream()
                    .noneMatch(profileGrant -> profileGrant.getRank().getId().equals("bypass"))) {
                source.sendMessage(CC.prefix("§cVous n'avez pas la permission d'exécuter cette commande.", CC.AKIRA_PREFIX));
                return;
            }
        }

        if (maintenanceHandler.getWhitelist().contains(player.toLowerCase())) {
            maintenanceHandler.getWhitelist().remove(player.toLowerCase());
            source.sendMessage(CC.prefix("§fLe joueur §a" + player + " §fa été §cdéwhitelist§f.", CC.AKIRA_PREFIX));
        } else {
            maintenanceHandler.getWhitelist().add(player.toLowerCase());
            source.sendMessage(CC.prefix("§fLe joueur §a" + player + " §fa été §awhitelist§f.", CC.AKIRA_PREFIX));
        }
    }

    @SubCommand(names = "clearwhitelist", description = "Clear la whitelist")
    public void clearWhitelist(CommandSource source) {
        MaintenanceHandler maintenanceHandler = velocityEngine.getMaintenanceHandler();
        maintenanceHandler.getWhitelist().clear();
        source.sendMessage(CC.prefix("La §fwhitelist §fa été §cclear§f.", CC.AKIRA_PREFIX));
    }
}