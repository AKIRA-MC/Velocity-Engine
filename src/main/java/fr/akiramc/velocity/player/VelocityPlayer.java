package fr.akiramc.velocity.player;

import com.google.common.base.Preconditions;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class VelocityPlayer {
    private final Player player;

    private UUID reply;

    // mute data
    private long expirationDate;
    private String reason;

    public VelocityPlayer(Player player) {
        this.player = player;

        Punishment punishment = API.getPunishmentHandler().getActivePunishment(player.getUniqueId(), PunishmentType.MUTE);
        if (punishment != null) {
            this.expirationDate = punishment.getExpirationDate();
            this.reason = punishment.getReason();
        } else {
            this.expirationDate = -1L;
            this.reason = null;
        }
    }

    public void removeMute() {
        this.expirationDate = -1L;
        this.reason = null;
    }

    public void setMute(Punishment punishment) {
        Preconditions.checkArgument(punishment.getType() == PunishmentType.MUTE, "Punishment must be a mute");

        this.expirationDate = punishment.getExpirationDate();
        this.reason = punishment.getReason();
    }
}
