package fr.akiramc.velocity.protocol.update;

import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.server.ClientServerData;
import fr.akiramc.shared.server.protocol.update.ServerCreatePacket;
import fr.akiramc.velocity.VelocityEngine;
import lombok.RequiredArgsConstructor;

import java.net.InetSocketAddress;

@RequiredArgsConstructor
public class ServerCreateListener implements PacketListener {

    private final VelocityEngine velocityEngine;

    @IncomingPacketHandler
    public void onReceive(ServerCreatePacket packet) {
        ClientServerData serverData = packet.getServerData();
        ProxyServer server = velocityEngine.getServer();

        ServerInfo serverInfo = new ServerInfo(serverData.getId(), InetSocketAddress.createUnresolved(serverData.getIp(), serverData.getPort()));

        System.out.println("ServerCreateListener: " + serverData.getId() + " " + serverData.getIp() + " " + serverData.getPort());

        server.getServer(serverData.getId())
                .ifPresentOrElse(registeredServer -> {
                    server.unregisterServer(registeredServer.getServerInfo());
                    server.registerServer(serverInfo);
                }, () -> server.registerServer(serverInfo));
    }

}
