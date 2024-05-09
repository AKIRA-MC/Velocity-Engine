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
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.impl.commands.punishment.PunishmentCommands;
import fr.akiramc.velocity.player.VelocityPlayer;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class MuteCommand {
    private final VelocityEngine velocityEngine;

    @Command(names = {"mute", "tempmute"}, description = "Muter un joueur", weight = RankWeight.MOD_TEST)
    public void mutePlayer(CommandSource source,
                           @Param(name = "joueur", completePlayers = true) String playerName,
                           @Param(name = "duration") String durationString,
                           @Param(name = "raison", wildcard = true) String reason) {
        if (source instanceof Player player) {
            Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!playerProfile.getRanks().isModerator()) {
                source.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
                return;
            }
        }

        long duration = TimeUtil.getDuration(durationString);
        PunishmentHandler punishmentHandler = API.getPunishmentHandler();

        if (duration == 0) {
            source.sendMessage(CC.error("Veuillez rentrer une durée valide."));
            return;
        }

        Profile profile = API.getProfileHandler().loadProfile(playerName);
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
                source.sendMessage(CC.error("Vous ne pouvez pas mute ce joueur."));
                return;
            }
        }

        if (punishmentHandler.getActivePunishment(profile.getUniqueId(), PunishmentType.MUTE) != null) {
            source.sendMessage(CC.error("Ce joueur a déjà un mute en cours."));
            return;
        }

        UUID executor = source instanceof Player player ? player.getUniqueId() : new UUID(0, 0);
        Punishment punishment = punishmentHandler.createPunishment(PunishmentType.MUTE, profile.getUniqueId(), executor, reason, duration);
        punishmentHandler.addPunishment(punishment);

        String punisherDisplay = source instanceof Player player
                ? API.getProfileHandler().getProfile(player.getUniqueId()).getRanks().getColor() + player.getUsername()
                : "§cConsole";
        String punishedDisplay = profile.getRanks().getColor() + profile.getName();
        Component message = CC.fromLegacy(" §8» " + punishedDisplay + "§f a été §6mute §fpar " + punisherDisplay + "§f pour §6" +
                reason + " §fpour une durée " + (duration == -1 ? "§6permanente" : "§6" + TimeUtil.formattedDuration(duration)) + "§f.");
        velocityEngine.getServer().getPlayer(profile.getUniqueId()).ifPresent(player -> {
            VelocityPlayer velocityPlayer = velocityEngine.getPlayerHandler().getPlayer(player);

            if (velocityPlayer != null) {
                velocityPlayer.setMute(punishment);
            }
        });

        Optional<Player> optPlayer = velocityEngine.getServer().getPlayer(profile.getUniqueId());
        ServerConnection connection = optPlayer.flatMap(Player::getCurrentServer).orElse(null);
        ServerInfo server = connection != null ? connection.getServerInfo() : null;
        PunishmentCommands.broadcastToServer(message, server, velocityEngine);
    }
}
