package fr.rhodless.velocity.queue;

import fr.rhodless.shared.protocol.IncomingPacketHandler;
import fr.rhodless.shared.protocol.PacketListener;
import fr.rhodless.shared.server.bukkit.queue.ClientQueueHandler;
import fr.rhodless.shared.server.bukkit.queue.impl.ClientUHCServerQueue;
import fr.rhodless.shared.server.protocol.queue.AddPlayerGameQueuePacket;
import fr.rhodless.shared.server.protocol.queue.AddPlayerUHCQueuePacket;
import fr.rhodless.shared.server.protocol.queue.QueueCreatePacket;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class QueueProtocolListener implements PacketListener {

    private final ClientQueueHandler queueHandler;

    @IncomingPacketHandler
    public void onAddPlayerGameQueue(AddPlayerGameQueuePacket packet) {
        queueHandler.getQueue(packet.getGroup()).addPlayer(packet.getUniqueId());
    }

    @IncomingPacketHandler
    public void onAddPlayerUHCQueue(AddPlayerUHCQueuePacket packet) {
        queueHandler.getQueue(packet.getServerId()).addPlayer(packet.getUniqueId());
    }

    @IncomingPacketHandler
    public void onQueueCreate(QueueCreatePacket packet) {
        queueHandler.getQueues().add(new ClientUHCServerQueue(packet.getServerId()));
    }


}
