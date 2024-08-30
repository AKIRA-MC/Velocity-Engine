package fr.akiramc.velocity.server.updater;

import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.player.VelocityPlayer;

import java.util.concurrent.TimeUnit;

public class MuteUpdaterThread {
    private final VelocityEngine velocityEngine;

    public MuteUpdaterThread(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        velocityEngine.getExecutorService().scheduleAtFixedRate(this::run, 0, 5, TimeUnit.SECONDS);
    }

    public void run() {
        for (VelocityPlayer value : velocityEngine.getPlayerHandler().getPlayers().values()) {
            if (value.getExpirationDate() == -1L || value.getReason() == null) {
                continue;
            }

            Punishment activePunishment = velocityEngine.getClientAPI().getPunishmentHandler()
                    .getActivePunishment(value.getPlayer().getUniqueId(), PunishmentType.MUTE);
            if (activePunishment == null) {
                value.removeMute();
                continue;
            }

            value.setMute(activePunishment);
        }
    }
}
