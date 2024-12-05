package fr.akiramc.velocity.server.mode;

import fr.akiramc.shared.mode.protocol.ModeRemovePacket;
import fr.akiramc.shared.mode.protocol.ModeUpdatePacket;
import fr.akiramc.velocity.VelocityEngine;

public class VelocityModeHandler {
    private final VelocityEngine velocityEngine;

    public VelocityModeHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        VelocityModeListener modeListener = new VelocityModeListener(velocityEngine, velocityEngine.getClientAPI().getModeHandler());
        velocityEngine.getClientAPI().getProtocolHandler().registerAdapter(ModeRemovePacket.class, modeListener);
        velocityEngine.getClientAPI().getProtocolHandler().registerAdapter(ModeUpdatePacket.class, modeListener);

        velocityEngine.getCommandHandler().registerCommandWithSubCommands(new ModeCommand(velocityEngine));
    }
}
