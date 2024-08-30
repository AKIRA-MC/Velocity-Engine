package fr.akiramc.velocity.server.updater;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.server.protocol.network.NetworkUpdatePacket;
import fr.akiramc.velocity.VelocityEngine;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class NetworkUpdaterThread {
    private final VelocityEngine velocityEngine;

    public NetworkUpdaterThread(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        velocityEngine.getExecutorService().scheduleAtFixedRate(this::run, 0, 500, TimeUnit.MILLISECONDS);
    }

    public void run() {
        Map<UUID, String> networkPlayers = new HashMap<>();
        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            allPlayer.getCurrentServer().ifPresent(conn -> networkPlayers.put(allPlayer.getUniqueId(), conn.getServerInfo().getName()));
        }
        velocityEngine.getClientAPI().getProtocolHandler().sendPacket(new NetworkUpdatePacket(networkPlayers));
    }
}
