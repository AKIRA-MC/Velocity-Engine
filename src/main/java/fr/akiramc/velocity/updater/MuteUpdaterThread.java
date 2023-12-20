package fr.akiramc.velocity.updater;

import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.player.VelocityPlayer;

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

                Punishment activePunishment = velocityEngine.getClientAPI().getPunishmentHandler()
                        .getActivePunishment(value.getPlayer().getUniqueId(), PunishmentType.MUTE);
                if (activePunishment == null) {
                    value.setExpirationDate(-1L);
                    value.setReason(null);
                    continue;
                }

                value.setExpirationDate(activePunishment.getExpirationDate());
                value.setReason(activePunishment.getReason());
            }

            try {
                Thread.sleep(5 * 1000L);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
