package fr.rhodless.velocity.queue;

import fr.rhodless.shared.protocol.IncomingPacketHandler;
import fr.rhodless.shared.protocol.PacketListener;
import fr.rhodless.shared.server.bukkit.queue.ClientQueueHandler;
import fr.rhodless.shared.server.bukkit.queue.ServerQueue;
import fr.rhodless.shared.server.bukkit.queue.impl.ClientUHCServerQueue;
import fr.rhodless.shared.server.protocol.queue.AddPlayerGameQueuePacket;
import fr.rhodless.shared.server.protocol.queue.AddPlayerUHCQueuePacket;
import fr.rhodless.shared.server.protocol.queue.QueueCreatePacket;
import fr.rhodless.shared.server.protocol.queue.RemovePlayerQueuePacket;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import javax.swing.*;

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

        queueHandler.getQueue(packet.getServerId()).addPlayer(packet.getUniqueId());
    }

    @IncomingPacketHandler
    public void onRemove(RemovePlayerQueuePacket packet) {
        ServerQueue serverQueue = queueHandler.getQueue(packet.getGroup());

        if (serverQueue != null) {
            serverQueue.removePlayer(packet.getUniqueId());

            VelocityEngine.getInstance().getServer().getPlayer(packet.getUniqueId()).ifPresent(player -> {
                player.sendActionBar(Component.empty());
            });

        }
    }

    @IncomingPacketHandler
    public void onQueueCreate(QueueCreatePacket packet) {
        queueHandler.addQueue(new ClientUHCServerQueue(packet.getServerId()));
    }
}
