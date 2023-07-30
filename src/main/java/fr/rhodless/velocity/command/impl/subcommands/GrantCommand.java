package fr.rhodless.velocity.command.impl.subcommands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.API;
import fr.rhodless.shared.profile.ProfileHandler;
import fr.rhodless.shared.profile.modules.rank.ProfileGrant;
import fr.rhodless.shared.profile.modules.rank.ClientProfileGrant;
import fr.rhodless.shared.rank.Rank;
import fr.rhodless.shared.rank.RankWeight;
import fr.rhodless.shared.util.TimeUtil;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.annotations.MainCommand;
import fr.rhodless.velocity.command.annotations.Param;
import fr.rhodless.velocity.command.annotations.SubCommand;
import fr.rhodless.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;

import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(names = "grant", helpCommand = "help", displayName = "Grant", weight = RankWeight.RESP)
public class GrantCommand {
    private final VelocityEngine engine;

    @SubCommand(names = "add", description = "Ajouter un grade", weight = RankWeight.RESP)
    public void addGrant(CommandSource source, @Param(name = "joueur", shouldTabCompletePlayers = true) String targetName, @Param(name = "rank") Rank rank, @Param(name = "duration") String durationString, @Param(name = "raison", baseValue = "Aucune raison", wildcard = true) String reason) {
        long duration = TimeUtil.getDuration(durationString);

        if (source instanceof Player player) {
            Rank playerRank = API.getProfileHandler().getProfile(player.getUniqueId()).getRanks().getActiveGrant().getRank();
            if (rank.getWeight() >= playerRank.getWeight()) {
                source.sendMessage(CC.error("Vous ne pouvez pas ajouter un grade supérieur au votre."));
                return;
            }
        }

        ProfileHandler profileHandler = API.getProfileHandler();
        profileHandler.loadProfile(targetName, profile -> {
            if (profile == null) {
                source.sendMessage(CC.error("Impossible de charger le profil de ce joueur."));
                return;
            }

            for (ProfileGrant activeGrant : profile.getRanks().getActiveGrants()) {
                if (activeGrant.getRankId().equals(rank.getId())) {
                    source.sendMessage(CC.error("Ce joueur a déjà ce grade."));
                    return;
                }
            }

            UUID issuer = source instanceof Player player ? player.getUniqueId() : new UUID(0, 0);
            ProfileGrant profileGrant = new ClientProfileGrant(rank.getId(), duration, issuer, reason);
            profile.getRanks().addGrant(profileGrant);
            profileHandler.saveProfile(profile);

            source.sendMessage(CC.fromLegacyPrefix("§fVous avez ajouté le grade §e" + rank.getName() + " §fau joueur §e" + profile.getName() +
                    (duration == -1 ? " §fpour une durée §cpermanente" : " §fpendant §e" + TimeUtil.getReallyNiceTime(duration))
                    + "§f pour la raison §e" + reason + "§f."));
        });
    }

    @SubCommand(names = "remove", description = "Supprimer un grade à un joueur", weight = RankWeight.RESP)
    public void removeGrant(CommandSource source, @Param(name = "joueur", shouldTabCompletePlayers = true) String targetName, @Param(name = "id") String id) {
        ProfileHandler profileHandler = API.getProfileHandler();
        profileHandler.loadProfile(targetName, profile -> {
            if (profile == null) {
                source.sendMessage(CC.error("Impossible de charger le profil de ce joueur."));
                return;
            }

            ProfileGrant profileGrant = profile.getRanks().getGrant(id);
            if (profileGrant == null) {
                source.sendMessage(CC.error("Ce joueur n'a pas ce grade."));
                return;
            }

            if (source instanceof Player player) {
                Rank playerRank = API.getProfileHandler().getProfile(player.getUniqueId()).getRanks().getActiveGrant().getRank();
                if (profileGrant.getRank().getWeight() >= playerRank.getWeight()) {
                    source.sendMessage(CC.error("Vous ne pouvez pas supprimer un grade supérieur au votre."));
                    return;
                }
            }

            profile.getRanks().deleteGrant(profileGrant);
            profileHandler.saveProfile(profile);

            source.sendMessage(CC.fromLegacyPrefix("§fVous avez supprimé le grant §e" + id + " §fau joueur §e" + profile.getName() + "§f."));
        });
    }

    @SubCommand(names = "list", description = "Liste des grades d'un joueur", weight = RankWeight.RESP)
    public void listGrants(CommandSource source, @Param(name = "joueur", shouldTabCompletePlayers = true) String targetName) {
        API.getProfileHandler().loadProfile(targetName, profile -> {
            if (profile == null) {
                source.sendMessage(CC.error("Impossible de charger le profil de ce joueur."));
                return;
            }

            if (profile.getRanks().getAllGrants().isEmpty()) {
                source.sendMessage(CC.error("Ce joueur n'a aucun grade."));
                return;
            }

            source.sendMessage(Component.empty());
            source.sendMessage(CC.fromLegacy(" §6§l┃§e §lGrants §7§o" + profile.getName() + "§7 » §f" + profile.getRanks().getAllGrants().size()));
            source.sendMessage(Component.empty());
            for (ProfileGrant profileGrant : profile.getRanks().getAllGrants()) {
                Rank rank = API.getRankHandler().getRank(profileGrant.getRankId());

                TextComponent.Builder text = Component.text();
                text.append(CC.fromLegacy(" §f▪ " + (profileGrant.isActive() ? "§a" : "§c") + rank.getName() + " §8- §f" + TimeUtil.getReallyNiceTime(profileGrant.getDuration())));
                text.hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.fromLegacyPrefix("Cliquez-ici pour §csupprimer§f.")));
                text.clickEvent(ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/grant remove " + profile.getName() + " " + profileGrant.getId()));

                source.sendMessage(text.build());
            }
            source.sendMessage(Component.empty());
        });
    }
}
