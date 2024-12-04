package fr.akiramc.velocity.queue.listener;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.server.bukkit.queue.ClientQueueHandler;
import fr.akiramc.shared.server.bukkit.queue.ServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientGameServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientUHCServerQueue;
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
    public void onAddPlayerUHCQueue(AddPlayerUHCQueuePacket packet) {
        if (queueHandler.getUHCQueue(packet.getUniqueId()) != null) {
            velocityEngine.getServer().getPlayer(packet.getUniqueId())
                    .ifPresent(player -> player.sendMessage(CC.prefix("§cVous faites déjà parti d'une file d'attente uhc.", CC.AKIRA_PREFIX)));
            return;
        }

        ServerQueue serverQueue = queueHandler.getQueue(packet.getServerId());

        if (serverQueue == null) {
            serverQueue = new ClientUHCServerQueue("", packet.getServerId());
            queueHandler.addQueue(serverQueue);
        }

        serverQueue.addPlayer(packet.getUniqueId());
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
    public void onQueueCreate(CreateUHCQueuePacket packet) {
        queueHandler.addQueue(new ClientUHCServerQueue(packet.getModeId(), packet.getServerId()));
    }

    @IncomingPacketHandler
    public void onQueueCreate(CreateGameQueuePacket packet) {
        queueHandler.addQueue(new ClientGameServerQueue(packet.getModeId(), packet.getServerId(), false));
    }
}
