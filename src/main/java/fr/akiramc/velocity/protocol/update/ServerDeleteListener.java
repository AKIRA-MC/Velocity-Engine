package fr.akiramc.velocity.protocol.update;

import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.server.ClientServerHandler;
import fr.akiramc.shared.server.protocol.update.ServerDeletePacket;
import fr.akiramc.velocity.VelocityEngine;

import java.util.Optional;

public class ServerDeleteListener extends fr.akiramc.shared.server.protocol.update.ServerDeleteListener {

    private final VelocityEngine velocityEngine;

    public ServerDeleteListener(ClientServerHandler serverHandler, VelocityEngine velocityEngine) {
        super(serverHandler);
        this.velocityEngine = velocityEngine;
    }

    @IncomingPacketHandler
    @Override
    public void onReceive(ServerDeletePacket packet) {
        super.onReceive(packet);

        String id = packet.getId();
        ProxyServer server = velocityEngine.getServer();

        Optional<RegisteredServer> registeredServer = server.getServer(id);
        if (registeredServer.isEmpty()) {
            return;
        }

        //server.unregisterServer(registeredServer.get().getServerInfo());
    }
}
