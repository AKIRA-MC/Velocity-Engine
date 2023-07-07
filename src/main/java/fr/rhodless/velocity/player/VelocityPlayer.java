package fr.rhodless.velocity.player;

import com.velocitypowered.api.proxy.Player;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VelocityPlayer {
    private final Player player;

    public VelocityPlayer(Player player) {
        this.player = player;

    }
}
