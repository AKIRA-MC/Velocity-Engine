package fr.rhodless.velocity.protocol.send;

import fr.rhodless.shared.protocol.IncomingPacketHandler;
import fr.rhodless.shared.protocol.PacketListener;
import fr.rhodless.shared.server.protocol.send.SendPlayerPacket;
import fr.rhodless.velocity.VelocityEngine;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class SendPlayerListener implements PacketListener {
    private final VelocityEngine velocityEngine;

    @IncomingPacketHandler
    public void onReceive(SendPlayerPacket packet) {
        UUID uniqueId = packet.getUniqueId();
        String serverName = packet.getServerName();

        velocityEngine.getServer().getPlayer(uniqueId).ifPresent(player ->
                velocityEngine.getServer().getServer(serverName).ifPresent(server -> player.createConnectionRequest(server).fireAndForget()));
    }
}
