package fr.akiramc.velocity.server.staff.commands.punishment;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.alts.Alt;
import fr.akiramc.shared.profile.modules.alts.ProfileAlts;
import fr.akiramc.shared.profile.modules.alts.protocol.ProfileAltAddPacket;
import fr.akiramc.shared.profile.modules.alts.protocol.ProfileAltRemovePacket;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.punishment.protocol.PunishmentAddPacket;
import fr.akiramc.shared.punishment.protocol.PunishmentRemovePacket;
import fr.akiramc.shared.punishment.protocol.PunishmentUpdatePacket;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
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
public class VelocityPunishmentListener implements PacketListener {

    private final VelocityEngine velocityEngine;
    private final StaffHandler staffHandler;

    @IncomingPacketHandler
    public void onAdd(PunishmentAddPacket packet) {
        Punishment punishment = packet.getPunishment();

        PlayerHandler playerHandler = velocityEngine.getPlayerHandler();
        Optional<Player> optPlayer = velocityEngine.getServer().getPlayer(punishment.getPlayer());
        if (punishment.getType() == PunishmentType.KICK) {
            optPlayer.ifPresent(player -> player.disconnect(staffHandler.getKickComponent(punishment)));
        }

        Profile profile = API.getProfileHandler().loadProfile(punishment.getPlayer());
        if (profile == null) {
            return;
        }

        List<UUID> uuids = new ArrayList<>(List.of(punishment.getPlayer()));
        ProfileAlts profileAlts = profile.getAlts();
        uuids.addAll(profileAlts.getAlts().stream().map(Alt::getUniqueId).toList());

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

    @IncomingPacketHandler
    public void onRemove(PunishmentRemovePacket packet) {
        Punishment punishment = packet.getPunishment();

        for (VelocityPlayer player : velocityEngine.getPlayerHandler().getPlayers().values()) {
            player.removePunishment(punishment);
        }
    }

    @IncomingPacketHandler
    public void onUpdate(PunishmentUpdatePacket packet) {
        Punishment punishment = packet.getPunishment();

        if (punishment.getType() != PunishmentType.MUTE && punishment.getType() != PunishmentType.BAN) {
            return;
        }

        for (VelocityPlayer player : velocityEngine.getPlayerHandler().getPlayers().values()) {
            player.updatePunishment(punishment);
        }
    }

    @IncomingPacketHandler
    public void onRemoveAlt(ProfileAltRemovePacket packet) {
        List<UUID> uuids = new ArrayList<>(List.of(packet.getUniqueId(), packet.getAltUniqueId()));

        for (UUID uuid : uuids) {
            VelocityPlayer velocityPlayer = velocityEngine.getPlayerHandler().getPlayer(uuid);
            if (velocityPlayer == null) {
                continue;
            }

            velocityPlayer.removeAltPunishment(uuid);
        }
    }

    @IncomingPacketHandler
    public void onAddAlt(ProfileAltAddPacket packet) {
        List<UUID> uuids = new ArrayList<>(List.of(packet.getUniqueId(), packet.getAltUniqueId()));

        for (UUID uuid : uuids) {
            VelocityPlayer velocityPlayer = velocityEngine.getPlayerHandler().getPlayer(uuid);
            if (velocityPlayer == null) {
                continue;
            }

            PunishmentHandler punishmentHandler = API.getPunishmentHandler();
            List<Punishment> punishments = punishmentHandler.getActivePunishmentsWithAlts(uuid);

            for (Punishment punishment : punishments) {
                if (punishment.getType() != PunishmentType.BAN && punishment.getType() != PunishmentType.MUTE) {
                    continue;
                }

                velocityPlayer.addPunishment(punishment);
            }
        }
    }
}
