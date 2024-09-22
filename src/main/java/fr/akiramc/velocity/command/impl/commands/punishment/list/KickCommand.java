package fr.akiramc.velocity.command.impl.commands.punishment.list;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.impl.commands.punishment.PunishmentCommands;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;

import java.util.UUID;

@RequiredArgsConstructor
public class KickCommand {
    private final VelocityEngine velocityEngine;

    @Command(names = "kick", weight = RankWeight.MOD_TEST)
    public void kickPlayer(CommandSource source, @Param(name = "joueur") Player target, @Param(name = "raison", wildcard = true) String reason) {
        if (source instanceof Player player) {
            Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!playerProfile.getRanks().isModerator()) {
                source.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
                return;
            }
        }

        PunishmentHandler punishmentHandler = API.getPunishmentHandler();

        Profile profile = API.getProfileHandler().loadProfile(target.getUniqueId());
        if (profile == null) {
            source.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        if (profile.isDisguiseProfile()) {
            source.sendMessage(CC.error("Ce joueur est un disguise §7(§4/§cwhois " + profile.getName() + "§7 §cpour plus d'informations§7)"));
            return;
        }

        if (source instanceof Player player) {
            Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            int targetWeight = profile.getRanks().getActiveGrant().getRank().getWeight();

            if (!playerProfile.getRanks().hasPermission(targetWeight + 1)) {
                source.sendMessage(CC.error("Vous ne pouvez pas kick ce joueur."));
                return;
            }
        }

        UUID executor = source instanceof Player player ? player.getUniqueId() : new UUID(0, 0);
        Punishment punishment = punishmentHandler.createPunishment(PunishmentType.KICK, profile.getUniqueId(), executor, reason);
        punishmentHandler.addPunishment(punishment);

        target.disconnect(velocityEngine.getStaffHandler().getKickComponent(punishment));

        String punisherDisplay = source instanceof Player player
                ? API.getProfileHandler().getProfile(player.getUniqueId()).getRanks().getColor() + player.getUsername()
                : "§cConsole";
        String punishedDisplay = profile.getRanks().getColor() + profile.getName();
        Component message = CC.fromLegacy(" §8» " + punishedDisplay + "§f a été §3kick §fpar " + punisherDisplay + "§f pour §3" + reason + "§f.");

        ServerConnection connection = target.getCurrentServer().orElse(null);
        ServerInfo server = connection != null ? connection.getServerInfo() : null;
        PunishmentCommands.broadcastToServer(message, server, velocityEngine);
    }
}
