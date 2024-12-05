package fr.akiramc.velocity.queue.listener;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerType;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeServerData;
import fr.akiramc.shared.server.bukkit.queue.ClientQueueHandler;
import fr.akiramc.shared.server.bukkit.queue.ServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientGameServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientHostServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ModeServerQueue;
import fr.akiramc.shared.server.protocol.queue.*;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;

@RequiredArgsConstructor
public class QueuePacketListener implements PacketListener {
    private final VelocityEngine velocityEngine;
    private final ClientQueueHandler queueHandler;

    @IncomingPacketHandler
    public void onAddPlayerGameQueue(AddPlayerGameQueuePacket packet) {
        if (queueHandler.getGameQueue(packet.getUniqueId()) != null) {
            velocityEngine.getServer().getPlayer(packet.getUniqueId())
                    .ifPresent(player -> player.sendMessage(CC.prefix("§cVous faites déjà parti d'une file d'attente de mini-jeu.", CC.AKIRA_PREFIX)));
            return;
        }
        queueHandler.getQueue(packet.getGroup()).addPlayer(packet.getUniqueId());
    }

    @IncomingPacketHandler
    public void onAddPlayerHostQueue(AddPlayerHostQueuePacket packet) {
        if (queueHandler.getHostQueue(packet.getUniqueId()) != null) {
            velocityEngine.getServer().getPlayer(packet.getUniqueId())
                    .ifPresent(player -> player.sendMessage(CC.prefix("§cVous faites déjà parti d'une file d'attente uhc.", CC.AKIRA_PREFIX)));
            return;
        }

        ServerQueue serverQueue = queueHandler.getQueue(packet.getServerId());

        ServerData serverData = velocityEngine.getClientAPI().getServerHandler().getServer(packet.getServerId());
        if (serverQueue == null && serverData instanceof ModeServerData modeServerData) {
            serverQueue = new ClientHostServerQueue(modeServerData.getGameMode().getId(), packet.getServerId());
            queueHandler.addQueue(serverQueue);
        }

        if (serverQueue == null) {
            return;
        }

        if (serverData instanceof ModeServerData modeServerData && modeServerData.getGameMode().isQueue()) {
            serverQueue.addPlayer(packet.getUniqueId());
        }
    }

    @IncomingPacketHandler
    public void onRemove(RemovePlayerQueuePacket packet) {
        ServerQueue serverQueue = queueHandler.getQueue(packet.getGroup());

        if (serverQueue != null) {
            serverQueue.removePlayer(packet.getUniqueId());

            velocityEngine.getServer().getPlayer(packet.getUniqueId()).ifPresent(player -> player.sendActionBar(Component.empty()));
        }
    }

    @IncomingPacketHandler
    public void onQueueCreate(CreateQueuePacket packet) {
        queueHandler.addQueue(new ClientHostServerQueue(packet.getModeId(), packet.getServerId()));
    }

}
