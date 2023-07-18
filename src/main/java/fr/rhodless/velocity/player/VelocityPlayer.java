package fr.rhodless.velocity.player;

import com.velocitypowered.api.proxy.Player;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class VelocityPlayer {
    private final Player player;

    private UUID reply;

    public VelocityPlayer(Player player) {
        this.player = player;
    }
}
