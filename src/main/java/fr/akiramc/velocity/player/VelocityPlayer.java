package fr.akiramc.velocity.player;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import fr.akiramc.velocity.VelocityEngine;
import lombok.Getter;
import lombok.Setter;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@Setter
public class VelocityPlayer {
    private final Player player;

    private UUID reply;

    private long latestDisguise = -1L;

    private final Table<BukkitServerType, PunishmentType, List<Punishment>> punishments = HashBasedTable.create();

    public VelocityPlayer(VelocityEngine velocityEngine, Player player) {
        this.player = player;

        velocityEngine.getExecutorService().execute(() -> {
            for (Punishment activePunishment : API.getPunishmentHandler().getActivePunishmentsWithAlts(player.getUniqueId())) {
                PunishmentType punishmentType = activePunishment.getType();

                if (punishmentType != PunishmentType.BAN && punishmentType != PunishmentType.MUTE) {
                    continue;
                }

                BukkitServerType serverType = activePunishment.getServerType();
                List<Punishment> punishmentList = punishments.get(serverType, punishmentType);
                if (punishmentList == null) {
                    punishmentList = new ArrayList<>();
                }

                punishmentList.add(activePunishment);
                punishments.put(serverType, punishmentType, punishmentList);
            }
        });
    }

    public void addPunishment(Punishment punishment) {
        BukkitServerType serverType = punishment.getServerType();
        PunishmentType punishmentType = punishment.getType();

        List<Punishment> punishmentList = punishments.get(serverType, punishmentType);
        if (punishmentList == null) {
            punishmentList = new ArrayList<>();
        }

        if (!punishmentList.contains(punishment)) {
            punishmentList.add(punishment);
            punishments.put(serverType, punishmentType, punishmentList);
        }
    }

    public void removePunishment(Punishment punishment) {
        BukkitServerType serverType = punishment.getServerType();
        PunishmentType punishmentType = punishment.getType();

        List<Punishment> punishmentList = punishments.get(serverType, punishmentType);
        if (punishmentList == null) {
            return;
        }

        if (punishmentList.remove(punishment)) {
            punishments.put(serverType, punishmentType, punishmentList);
        }
    }

    public Punishment getPunishment(BukkitServerType serverType, PunishmentType punishmentType) {
        if (serverType == BukkitServerType.ALL) {
            List<Punishment> punishmentList = punishments.column(punishmentType).values().stream()
                    .flatMap(List::stream)
                    .collect(Collectors.toList());

            if (punishmentList.isEmpty()) {
                return null;
            }

            return sortedPunishment(punishmentList);
        }

        List<Punishment> punishmentList = punishments.get(serverType, punishmentType);
        if (punishmentList == null || punishmentList.isEmpty()) {
            return null;
        }

        return sortedPunishment(punishmentList);
    }

    public void updatePunishment(Punishment punishment) {
        BukkitServerType serverType = punishment.getServerType();
        PunishmentType punishmentType = punishment.getType();

        List<Punishment> punishmentList = punishments.get(serverType, punishmentType);
        if (punishmentList == null) {
            return;
        }

        for (int i = 0; i < punishmentList.size(); i++) {
            Punishment p = punishmentList.get(i);
            if (p.getId().equals(punishment.getId())) {
                punishmentList.set(i, punishment);
            }
        }

        punishmentList.removeIf(punishment1 -> !punishment1.isValid());
        punishments.put(serverType, punishmentType, punishmentList);
    }

    private Punishment sortedPunishment(List<Punishment> punishments) {
        if (punishments.isEmpty()) {
            return null;
        }

        punishments.removeIf(p -> !p.isValid());
        return punishments.stream().min((p1, p2) -> {
            boolean p1IsTargetPlayer = p1.getPlayer().equals(player.getUniqueId());
            boolean p2IsTargetPlayer = p2.getPlayer().equals(player.getUniqueId());

            if (p1IsTargetPlayer != p2IsTargetPlayer) {
                return p1IsTargetPlayer ? -1 : 1;
            }

            long exp1 = p1.getExpirationDate();
            long exp2 = p2.getExpirationDate();

            if (exp1 == -1 && exp2 != -1) return 1;
            if (exp1 != -1 && exp2 == -1) return -1;
            if (exp1 == -1 && exp2 == -1) return 0;

            return Long.compare(exp1, exp2);
        }).orElse(null);
    }

    public void removeAltPunishment(Set<UUID> uuids) {
        List<List<Punishment>> punishmentList = punishments.values().stream().toList();

        if (punishmentList.isEmpty()) {
            return;
        }

        for (List<Punishment> punishmentCollection : punishmentList) {
            punishmentCollection.removeIf(p -> uuids.contains(p.getPlayer()) && !p.getPlayer().equals(player.getUniqueId()));
        }
    }
}
