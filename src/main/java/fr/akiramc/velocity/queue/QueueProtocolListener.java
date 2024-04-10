package fr.akiramc.velocity.queue;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.server.bukkit.queue.ClientQueueHandler;
import fr.akiramc.shared.server.bukkit.queue.ServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientUHCServerQueue;
import fr.akiramc.shared.server.protocol.queue.AddPlayerGameQueuePacket;
import fr.akiramc.shared.server.protocol.queue.AddPlayerUHCQueuePacket;
import fr.akiramc.shared.server.protocol.queue.QueueCreatePacket;
import fr.akiramc.shared.server.protocol.queue.RemovePlayerQueuePacket;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;

@RequiredArgsConstructor
public class QueueProtocolListener implements PacketListener {
    private final ClientQueueHandler queueHandler;

    @IncomingPacketHandler
    public void onAddPlayerGameQueue(AddPlayerGameQueuePacket packet) {
        if (queueHandler.getGameQueue(packet.getUniqueId()) != null) {
            VelocityEngine.getInstance().getServer().getPlayer(packet.getUniqueId())
                    .ifPresent(player -> player.sendMessage(CC.error("Vous faites déjà parti d'une file d'attente de mini-jeu.")));
            return;
        }
        queueHandler.getQueue(packet.getGroup()).addPlayer(packet.getUniqueId());
    }

    @IncomingPacketHandler
    public void onAddPlayerUHCQueue(AddPlayerUHCQueuePacket packet) {
        if (queueHandler.getUHCQueue(packet.getUniqueId()) != null) {
            VelocityEngine.getInstance().getServer().getPlayer(packet.getUniqueId())
                    .ifPresent(player -> player.sendMessage(CC.error("Vous faites déjà parti d'une file d'attente uhc.")));
            return;
        }

        ServerQueue serverQueue = queueHandler.getQueue(packet.getServerId());

        if (serverQueue == null) {
            serverQueue = new ClientUHCServerQueue(packet.getServerId());
            queueHandler.addQueue(serverQueue);
        }

        serverQueue.addPlayer(packet.getUniqueId());
    }

    @IncomingPacketHandler
    public void onRemove(RemovePlayerQueuePacket packet) {
        ServerQueue serverQueue = queueHandler.getQueue(packet.getGroup());

        if (serverQueue != null) {
            serverQueue.removePlayer(packet.getUniqueId());

            VelocityEngine velocityEngine = VelocityEngine.getInstance();

            velocityEngine.getServer().getPlayer(packet.getUniqueId()).ifPresent(player -> {
                velocityEngine.getActionBarHandler().removeActionBarValue(player, packet.getGroup());
            });

        }
    }

    @IncomingPacketHandler
    public void onQueueCreate(QueueCreatePacket packet) {
        queueHandler.addQueue(new ClientUHCServerQueue(packet.getServerId()));
    }
}
