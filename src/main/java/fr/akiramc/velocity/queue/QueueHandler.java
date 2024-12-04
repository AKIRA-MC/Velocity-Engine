package fr.akiramc.velocity.queue;

import com.velocitypowered.api.event.EventManager;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.server.protocol.queue.*;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.CommandHandler;
import fr.akiramc.velocity.queue.commands.QueueCommands;
import fr.akiramc.velocity.queue.listener.QueueListener;
import fr.akiramc.velocity.queue.listener.QueuePacketListener;

public class QueueHandler {
    private final VelocityEngine velocityEngine;

    public QueueHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        this.registerListeners();
        this.registerPackets();
        this.registerCommands();
    }

    private void registerListeners() {
        EventManager eventManager = velocityEngine.getServer().getEventManager();

        eventManager.register(velocityEngine, new QueueListener(velocityEngine, velocityEngine.getClientAPI().getQueueHandler()));
    }

    private void registerPackets() {
        ClientAPI clientAPI = velocityEngine.getClientAPI();
        ProtocolHandler protocolHandler = clientAPI.getProtocolHandler();

        QueuePacketListener queuePacketListener = new QueuePacketListener(velocityEngine, clientAPI.getQueueHandler());
        protocolHandler.registerAdapter(AddPlayerGameQueuePacket.class, queuePacketListener);
        protocolHandler.registerAdapter(AddPlayerUHCQueuePacket.class, queuePacketListener);
        protocolHandler.registerAdapter(CreateUHCQueuePacket.class, queuePacketListener);
        protocolHandler.registerAdapter(CreateGameQueuePacket.class, queuePacketListener);
        protocolHandler.registerAdapter(RemovePlayerQueuePacket.class, queuePacketListener);
    }

    private void registerCommands() {
        CommandHandler commandHandler = velocityEngine.getCommandHandler();

        commandHandler.registerCommands(new QueueCommands(velocityEngine));
    }
}
