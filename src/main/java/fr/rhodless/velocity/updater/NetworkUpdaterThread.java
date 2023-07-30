package fr.rhodless.velocity.updater;

import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.server.protocol.network.NetworkUpdatePacket;
import fr.rhodless.velocity.VelocityEngine;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NetworkUpdaterThread extends Thread {
    private final VelocityEngine velocityEngine;

    public NetworkUpdaterThread(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        this.start();
    }

    @Override
    public void run() {
        while (true) {
            Map<UUID, String> networkPlayers = new HashMap<>();
            for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
                allPlayer.getCurrentServer().ifPresent(conn -> networkPlayers.put(allPlayer.getUniqueId(), conn.getServerInfo().getName()));
            }
            velocityEngine.getClientAPI().getProtocolHandler().sendPacket(new NetworkUpdatePacket(networkPlayers));

            try {
                Thread.sleep(500L);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
