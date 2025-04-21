package fr.akiramc.velocity.server.commands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.rank.ClientProfileGrant;
import fr.akiramc.shared.profile.modules.rank.ProfileGrant;
import fr.akiramc.shared.protocol.impl.GrantListMenuPacket;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(names = "grant", helpCommand = "help", displayName = "Grant", weight = RankWeight.RESP)
public class GrantCommand {
    private final VelocityEngine engine;

    @SubCommand(names = "add", description = "Ajouter un grade", weight = RankWeight.RESP)
    public void addGrant(CommandSource source,
                         @Param(name = "joueur", completePlayers = true) String targetName,
                         @Param(name = "rank") Rank rank, @Param(name = "duration") String durationString,
                         @Param(name = "raison", baseValue = "Aucune raison", wildcard = true) String reason) {
        long duration = TimeUtil.getDuration(durationString);

        if (source instanceof Player player) {
            Rank playerRank = API.getProfileHandler().getProfile(player.getUniqueId()).getRanks().getActiveGrant().getRank();
            if (rank.getWeight() >= playerRank.getWeight()) {
                source.sendMessage(CC.parseText("§cVous ne pouvez pas ajouter un grade supérieur au votre."));
                return;
            }

            if (playerRank.getWeight() < 1000 && rank.getId().equals("anticheat")) {
                source.sendMessage(CC.parseText("§cVous ne pouvez pas ajouter le grade " + rank.getName() + "."));
                return;
            }
        }

        ProfileHandler profileHandler = API.getProfileHandler();
        profileHandler.loadProfile(targetName, profile -> {
            if (profile == null) {
                source.sendMessage(CC.parseText("§cImpossible de charger le profil de ce joueur."));
                return;
            }

            for (ProfileGrant activeGrant : profile.getRanks().getActiveGrants()) {
                if (activeGrant.getRankId().equals(rank.getId())) {
                    source.sendMessage(CC.parseText("§cCe joueur a déjà ce grade."));
                    return;
                }
            }

            UUID issuer = source instanceof Player player ? player.getUniqueId() : new UUID(0, 0);
            ProfileGrant profileGrant = new ClientProfileGrant(rank.getId(), duration, issuer, reason);
            profile.getRanks().addGrant(profileGrant);
            profileHandler.saveProfile(profile);

            source.sendMessage(CC.parseText("§fVous avez ajouté le grade §e" + rank.getName() + " §fau joueur §e" + profile.getName() +
                    (duration == -1 ? " §fpour une durée §cpermanente" : " §fpendant §e" + TimeUtil.getReallyNiceTime(duration))
                    + "§f pour la raison §e" + reason + "§f."));
        });
    }

    @SubCommand(names = "remove", description = "Supprimer un grade à un joueur", weight = RankWeight.RESP)
    public void removeGrant(CommandSource source,
                            @Param(name = "joueur", completePlayers = true) String targetName,
                            @Param(name = "id") String id) {
        ProfileHandler profileHandler = API.getProfileHandler();
        profileHandler.loadProfile(targetName, profile -> {
            if (profile == null) {
                source.sendMessage(CC.parseText("§cImpossible de charger le profil de ce joueur."));
                return;
            }

            ProfileGrant profileGrant = profile.getRanks().getGrant(id);
            if (profileGrant == null) {
                source.sendMessage(CC.parseText("§cCe joueur n'a pas ce grade."));
                return;
            }

            if (source instanceof Player player) {
                Rank playerRank = API.getProfileHandler().getProfile(player.getUniqueId()).getRanks().getActiveGrant().getRank();
                if (profileGrant.getRank().getWeight() >= playerRank.getWeight()) {
                    source.sendMessage(CC.parseText("§cVous ne pouvez pas supprimer un grade supérieur au votre."));
                    return;
                }

                Rank rank = profileGrant.getRank();
                if (playerRank.getWeight() < 1000 && rank.getId().equals("anticheat")) {
                    source.sendMessage(CC.parseText("§cVous ne pouvez pas supprimer le grade " + rank.getName() + "."));
                    return;
                }
            }

            profile.getRanks().deleteGrant(profileGrant);
            profileHandler.saveProfile(profile);

            source.sendMessage(CC.parseText("§fVous avez supprimé le grant §e" + id + " §fau joueur §e" + profile.getName() + "§f."));
        });
    }

    @SubCommand(names = "list", description = "Liste des grades d'un joueur", weight = RankWeight.RESP)
    public void listGrants(CommandSource source, @Param(name = "joueur", completePlayers = true) String targetName) {
        if (!(source instanceof Player player)) {
            source.sendMessage(CC.parseText("§cVous devez être un joueur pour utiliser cette commande."));
            return;
        }

        API.getProfileHandler().loadProfile(targetName, profile -> {

            if (profile == null) {
                player.sendMessage(CC.parseText("§cImpossible de charger le profil de ce joueur."));
                return;
            }

            if (profile.getRanks().getAllGrants().isEmpty()) {
                player.sendMessage(CC.parseText("§cCe joueur n'a aucun grade."));
                return;
            }

            API.getProtocolHandler().sendPacket(new GrantListMenuPacket(player.getUniqueId(), targetName));
        });
    }
}
