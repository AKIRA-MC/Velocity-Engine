package fr.akiramc.velocity.server.updater;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.protocol.discord.Channel;
import fr.akiramc.shared.protocol.discord.DiscordMessagePacket;
import fr.akiramc.shared.server.protocol.network.NetworkUpdatePacket;
import fr.akiramc.velocity.VelocityEngine;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class NetworkUpdaterThread {
    private final VelocityEngine velocityEngine;

    private int ticks = 0;

    public NetworkUpdaterThread(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        velocityEngine.getExecutorService().scheduleAtFixedRate(this::run, 0, 500, TimeUnit.MILLISECONDS);
    }

    public void run() {
        ticks++;

        Map<UUID, String> networkPlayers = new HashMap<>();
        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            allPlayer.getCurrentServer().ifPresent(conn -> networkPlayers.put(allPlayer.getUniqueId(), conn.getServerInfo().getName()));
        }
        velocityEngine.getClientAPI().getProtocolHandler().sendPacket(new NetworkUpdatePacket(networkPlayers));

        if (ticks % 10 == 0) {
            String fullStr = String.join("\n", velocityEngine.getServerHandler().getToSendDiscord());
            velocityEngine.getServerHandler().getToSendDiscord().clear();

            DiscordMessagePacket packet = new DiscordMessagePacket(Channel.LOGS_COMMANDS, fullStr);
            velocityEngine.getClientAPI().getProtocolHandler().sendPacket(packet);
        }
    }
}
