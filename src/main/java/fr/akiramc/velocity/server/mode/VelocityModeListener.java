package fr.akiramc.velocity.server.mode;

import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.ClientMode;
import fr.akiramc.shared.mode.ClientModeHandler;
import fr.akiramc.shared.mode.impl.ClientMiniGameMode;
import fr.akiramc.shared.mode.impl.MiniGameMode;
import fr.akiramc.shared.mode.protocol.DefaultModeListener;
import fr.akiramc.shared.mode.protocol.ModeRemovePacket;
import fr.akiramc.shared.mode.protocol.ModeUpdatePacket;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientGameServerQueue;

public class VelocityModeListener extends DefaultModeListener {
    public VelocityModeListener(ClientModeHandler modeHandler) {
        super(modeHandler);
    }

    @IncomingPacketHandler
    @Override
    public void onRemove(ModeRemovePacket packet) {
        super.onRemove(packet);

        API.getQueueHandler().removeQueue(packet.getMode().getServiceName());
    }

    @IncomingPacketHandler
    @Override
    public void onUpdate(ModeUpdatePacket packet) {
        super.onUpdate(packet);

        ClientMode mode = packet.getMode();

        if (mode instanceof ClientMiniGameMode && mode.isQueue()) {
            API.getQueueHandler().addQueue(new ClientGameServerQueue(mode.getServiceName()));
        }
    }
}
