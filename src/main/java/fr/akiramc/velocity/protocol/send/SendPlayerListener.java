package fr.akiramc.velocity.protocol.send;

import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.server.protocol.send.SendPlayerPacket;
import fr.akiramc.velocity.VelocityEngine;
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
