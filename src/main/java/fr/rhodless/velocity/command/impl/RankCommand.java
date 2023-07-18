package fr.rhodless.velocity.command.impl;

import com.velocitypowered.api.command.CommandSource;
import fr.rhodless.shared.rank.ClientRank;
import fr.rhodless.shared.rank.Rank;
import fr.rhodless.shared.rank.RankHandler;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.annotations.MainCommand;
import fr.rhodless.velocity.command.annotations.Param;
import fr.rhodless.velocity.command.annotations.SubCommand;
import fr.rhodless.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.HoverEvent;

@RequiredArgsConstructor
@MainCommand(names = "rank", displayName = "Grades", helpCommand = "help", onlyMod = true)
public class RankCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "list", description = "Liste des grades", onlyAdmin = true)
    public void list(CommandSource commandSource) {
        RankHandler rankHandler = velocityEngine.getClient().getRankHandler();

        if (rankHandler.getRanks().isEmpty()) {
            commandSource.sendMessage(CC.error("Il n'y a aucun grade sur le serveur."));
            return;
        }

        commandSource.sendMessage(Component.empty());
        commandSource.sendMessage(CC.fromLegacy(" §6§l┃§e §lGrades§7 » §f" + rankHandler.getRanks().size()));
        commandSource.sendMessage(Component.empty());
        for (Rank rank : rankHandler.getRanks()) {
            TextComponent.Builder component = Component.text();
            component.append(CC.fromLegacy(" §f▪ §6" + rank.getName() + " §8- §f" + rank.getId()));

            component.hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.fromLegacy("§6Informations\n" + "\n" +
                    "§7ID: §f" + rank.getId() + "\n" +
                    "§7Weight: §f" + rank.getWeight() + "\n" +
                    " " + "\n" +
                    "§7Nom: §f" + rank.getName() + "\n" +
                    "§7Prefix: §f" + rank.getPrefix() + "\n" +
                    " " + "\n" +
                    "§7Administrateur: " + (rank.isAdministrator() ? "§aOui" : "§cNon") + "\n" +
                    "§7Modérateur: " + (rank.isMod() ? "§aOui" : "§cNon") + "\n" +
                    " " + "\n" +
                    "§7Hosts illimités: " + (rank.isUnlimitedHosts() ? "§aOui" : "§cNon")
            )));

            commandSource.sendMessage(component.build());
        }
        commandSource.sendMessage(Component.empty());
    }

    @SubCommand(names = "create", description = "Créer un grade", onlyAdmin = true)
    public void create(CommandSource commandSource, @Param(name = "id") String id, @Param(name = "name") String name) {
        RankHandler rankHandler = velocityEngine.getClient().getRankHandler();

        if (rankHandler.getRank(id) != null) {
            commandSource.sendMessage(CC.error("Le grade §4" + id + " §cexiste déjà."));
            return;
        }

        Rank rank = new ClientRank(id, CC.translateAlternateColorCodes(name), id, 0, false, false, false);
        rankHandler.addRank(rank);

        commandSource.sendMessage(CC.fromLegacyPrefix("Le grade §e" + rank.getId() + " §fa été créé."));
    }

    @SubCommand(names = "delete", description = "Supprimer un grade", onlyAdmin = true)
    public void delete(CommandSource commandSource, @Param(name = "grade") Rank rank) {
        RankHandler rankHandler = velocityEngine.getClient().getRankHandler();

        rankHandler.removeRank(rank);

        commandSource.sendMessage(CC.fromLegacyPrefix("Le grade §e" + rank.getId() + " §fa été supprimé."));
    }

    @SubCommand(names = "refresh", description = "Rafraîchir les grades", onlyAdmin = true)
    public void refresh(CommandSource commandSource) {
        RankHandler rankHandler = velocityEngine.getClient().getRankHandler();

        rankHandler.refreshRanks();

        commandSource.sendMessage(CC.fromLegacyPrefix("§aLes grades ont été rafraîchis."));
    }

    @SubCommand(names = "toggleadmin", description = "Définir un grade comme administrateur", onlyAdmin = true)
    public void setAdmin(CommandSource commandSource, @Param(name = "grade") Rank rank) {
        RankHandler rankHandler = velocityEngine.getClient().getRankHandler();

        rank.setAdministrator(!rank.isAdministrator());
        rankHandler.updateRank(rank);

        commandSource.sendMessage(CC.fromLegacyPrefix("Le grade §e" + rank.getId() + " §fa été défini comme " + (rank.isAdministrator() ? "§aadministrateur" : "§cnon administrateur§f") + "."));
    }

    @SubCommand(names = "togglemod", description = "Définir un grade comme modérateur", onlyAdmin = true)
    public void setMod(CommandSource commandSource, @Param(name = "grade") Rank rank) {
        RankHandler rankHandler = velocityEngine.getClient().getRankHandler();

        rank.setMod(!rank.isMod());
        rankHandler.updateRank(rank);

        commandSource.sendMessage(CC.fromLegacyPrefix("Le grade §e" + rank.getId() + " §fa été défini comme " + (rank.isMod() ? "§amodérateur" : "§cnon modérateur§f") + "."));
    }

    @SubCommand(names = "toggleunlimitedhosts", description = "Ajouter des host illimités à un grade", onlyAdmin = true)
    public void setUnlimitedHost(CommandSource commandSource, @Param(name = "grade") Rank rank) {
        RankHandler rankHandler = velocityEngine.getClient().getRankHandler();

        rank.setUnlimitedHosts(!rank.isUnlimitedHosts());
        rankHandler.updateRank(rank);

        commandSource.sendMessage(CC.fromLegacyPrefix("Le grade §e" + rank.getId() + " §fa été défini comme " + (rank.isUnlimitedHosts() ? "§aillimité" : "§cnon illimité§f") + "."));
    }

    @SubCommand(names = "setweight", description = "Définir le poids d'un grade", onlyAdmin = true)
    public void setWeight(CommandSource commandSource, @Param(name = "grade") Rank rank, @Param(name = "weight") int weight) {
        if (weight > 100) {
            commandSource.sendMessage(CC.error("Le poids ne peut pas être supérieur à 100."));
            return;
        }

        if (weight < 0) {
            commandSource.sendMessage(CC.error("Le poids ne peut pas être inférieur à 0."));
            return;
        }

        RankHandler rankHandler = velocityEngine.getClient().getRankHandler();

        rank.setWeight(weight);
        rankHandler.updateRank(rank);

        commandSource.sendMessage(CC.fromLegacyPrefix("Le poids du grade §e" + rank.getId() + " §fa été défini à §e" + weight + "§f."));
    }

    @SubCommand(names = "setname", description = "Définir le nom d'un grade", onlyAdmin = true)
    public void setName(CommandSource commandSource, @Param(name = "grade") Rank rank, @Param(name = "name") String name) {
        RankHandler rankHandler = velocityEngine.getClient().getRankHandler();

        rank.setName(CC.translateAlternateColorCodes(name));
        rankHandler.updateRank(rank);

        commandSource.sendMessage(CC.fromLegacyPrefix("Le nom du grade §e" + rank.getId() + " §fa été défini à §e" + name + "§f."));
    }

    @SubCommand(names = "setprefix", description = "Définir le prefix d'un grade", onlyAdmin = true)
    public void setPrefix(CommandSource commandSource, @Param(name = "grade") Rank rank, @Param(name = "prefix") String name) {
        RankHandler rankHandler = velocityEngine.getClient().getRankHandler();

        rank.setPrefix(CC.translateAlternateColorCodes(name));
        rankHandler.updateRank(rank);

        commandSource.sendMessage(CC.fromLegacyPrefix("Le nom du grade §e" + rank.getId() + " §fa été défini à §e" + name + "§f."));
    }
}
