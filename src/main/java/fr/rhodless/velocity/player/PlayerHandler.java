package fr.rhodless.velocity.player;

import com.velocitypowered.api.proxy.Player;
import fr.rhodless.velocity.VelocityEngine;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class PlayerHandler {
    private final VelocityEngine velocityEngine;
    private final Map<UUID, VelocityPlayer> players = new HashMap<>();

    public PlayerHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;
    }

    public VelocityPlayer getPlayer(Player player) {
        if (!players.containsKey(player.getUniqueId())) {
            players.put(player.getUniqueId(), new VelocityPlayer(player));
        }

        return players.get(player.getUniqueId());
    }

    public void unregisterPlayer(Player player) {
        players.remove(player.getUniqueId());
    }
}
