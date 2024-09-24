package fr.akiramc.velocity.server.disguise;

import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.protocol.impl.disguise.PlayerDisguisePacket;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.CommandHandler;

public class VelocityDisguiseHandler {
    private final VelocityEngine velocityEngine;

    public VelocityDisguiseHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        CommandHandler commandHandler = velocityEngine.getCommandHandler();
        commandHandler.registerCommands(new DisguiseCommand(velocityEngine));

        ProtocolHandler protocolHandler = velocityEngine.getClientAPI().getProtocolHandler();
        protocolHandler.registerAdapter(PlayerDisguisePacket.class, new VelocityDisguiseListener(velocityEngine, velocityEngine.getClientAPI().getProfileHandler()));
    }
}
