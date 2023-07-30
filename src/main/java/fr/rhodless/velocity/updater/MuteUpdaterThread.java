package fr.rhodless.velocity.updater;

import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.punishment.Punishment;
import fr.rhodless.shared.punishment.PunishmentType;
import fr.rhodless.shared.server.protocol.network.NetworkUpdatePacket;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.player.VelocityPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MuteUpdaterThread extends Thread {
    private final VelocityEngine velocityEngine;

    public MuteUpdaterThread(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        this.start();
    }

    @Override
    public void run() {
        while (true) {
            for (VelocityPlayer value : velocityEngine.getPlayerHandler().getPlayers().values()) {
                if (value.getExpirationDate() == -1L || value.getReason() == null) {
                    continue;
                }

                Punishment activePunishment = velocityEngine.getClientAPI().getPunishmentHandler().getActivePunishment(value.getPlayer().getUniqueId(), PunishmentType.MUTE);
                if (activePunishment == null) {
                    continue;
                }

                if (activePunishment.getExpirationDate() != value.getExpirationDate()) {
                    value.setExpirationDate(activePunishment.getExpirationDate());
                    value.setReason(activePunishment.getReason());
                }
            }

            try {
                Thread.sleep(10 * 1000L);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
