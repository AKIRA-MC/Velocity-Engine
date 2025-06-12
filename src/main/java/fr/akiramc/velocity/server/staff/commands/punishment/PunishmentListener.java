package fr.akiramc.velocity.server.staff.commands.punishment;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.akiramc.shared.API;
import fr.akiramc.shared.event.Listener;
import fr.akiramc.shared.event.Subscribe;
import fr.akiramc.shared.ip.alt.Alt;
import fr.akiramc.shared.ip.alt.event.AltEvent;
import fr.akiramc.shared.ip.profile.AltProfile;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.punishment.event.list.PunishmentAddEvent;
import fr.akiramc.shared.punishment.event.list.PunishmentRemoveEvent;
import fr.akiramc.shared.punishment.event.list.PunishmentUpdateEvent;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.player.PlayerHandler;
import fr.akiramc.velocity.player.VelocityPlayer;
import fr.akiramc.velocity.server.staff.StaffHandler;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;

import java.util.*;

@RequiredArgsConstructor
public class PunishmentListener implements Listener {

    private final VelocityEngine velocityEngine;
    private final StaffHandler staffHandler;

    @Subscribe
    public void onAdd(PunishmentAddEvent event) {
        Punishment punishment = event.getPunishment();

        PlayerHandler playerHandler = velocityEngine.getPlayerHandler();
        Optional<Player> optPlayer = velocityEngine.getServer().getPlayer(punishment.getPlayer());
        if (punishment.getType() == PunishmentType.KICK) {
            optPlayer.ifPresent(player -> player.disconnect(staffHandler.getKickComponent(punishment)));
        }

        Profile profile = API.getProfileHandler().loadProfile(punishment.getPlayer());
        AltProfile altProfile = API.getIpHandler().loadAltProfile(punishment.getPlayer());
        if (profile == null || altProfile == null) {
            return;
        }

        List<UUID> uuids = new ArrayList<>(List.of(punishment.getPlayer()));
        uuids.addAll(altProfile.getAlts().stream().filter(alt -> !alt.isUnlinked()).map(Alt::getTargetId).toList());

        for (UUID uuid : uuids) {
            VelocityPlayer player = playerHandler.getPlayer(uuid);
            if (player == null) {
                continue;
            }

            if (punishment.getType() != PunishmentType.BAN && punishment.getType() != PunishmentType.MUTE) {
                continue;
            }

            player.addPunishment(punishment);
        }

        String color = punishment.getType() == PunishmentType.BAN ? "§c" : punishment.getType() == PunishmentType.MUTE ? "§6" : "§3";
        String punishedDisplay = profile.getRanks().getColor() + profile.getName();

        Component message = CC.parseText(" §8» " + punishedDisplay + "§f a été " + color + punishment.getType().getName().toLowerCase() + " §fpour " + color +
                punishment.getReason() + (punishment.getType() == PunishmentType.KICK ? "§f." : " §fpour une durée " + (punishment.getExpirationDate() == -1 ? color + "permanente" : "de " + color + TimeUtil.formattedDuration(punishment.getDuration())) + "§f."));


        ServerConnection connection = optPlayer.flatMap(Player::getCurrentServer).orElse(null);
        ServerInfo server = connection != null ? connection.getServerInfo() : null;
        PunishmentCommands.broadcastToServer(message, server, velocityEngine);
    }

    @Subscribe
    public void onRemove(PunishmentRemoveEvent eventg) {
        Punishment punishment = eventg.getPunishment();

        for (VelocityPlayer player : velocityEngine.getPlayerHandler().getPlayers().values()) {
            player.removePunishment(punishment);
        }
    }

    @Subscribe
    public void onUpdate(PunishmentUpdateEvent packet) {
        Punishment punishment = packet.getPunishment();

        if (punishment.getType() != PunishmentType.MUTE && punishment.getType() != PunishmentType.BAN) {
            return;
        }

        for (VelocityPlayer player : velocityEngine.getPlayerHandler().getPlayers().values()) {
            player.updatePunishment(punishment);
        }
    }

    @Subscribe
    public void onAlt(AltEvent event) {
        AltEvent.Result result = event.getResult();
        Set<UUID> uuids = Set.of(event.getUniqueId(), event.getAltUniqueId());

        for (UUID uuid : uuids) {
            VelocityPlayer velocityPlayer = velocityEngine.getPlayerHandler().getPlayer(uuid);
            if (velocityPlayer == null) {
                continue;
            }

            if (result == AltEvent.Result.ADD) {
                PunishmentHandler punishmentHandler = API.getPunishmentHandler();
                List<Punishment> punishments = punishmentHandler.getActivePunishmentsWithAlts(uuid);

                for (Punishment punishment : punishments) {
                    if (punishment.getType() != PunishmentType.BAN && punishment.getType() != PunishmentType.MUTE) {
                        continue;
                    }

                    velocityPlayer.addPunishment(punishment);
                }
                continue;
            }

            if (result == AltEvent.Result.REMOVE) {
                velocityPlayer.removeAltPunishment(uuids);
            }
        }
    }
}
