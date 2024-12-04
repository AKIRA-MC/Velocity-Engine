package fr.akiramc.velocity.server.mode;

import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.ClientMode;
import fr.akiramc.shared.mode.ClientModeHandler;
import fr.akiramc.shared.mode.impl.ClientMiniGameMode;
import fr.akiramc.shared.mode.impl.ClientUHCMode;
import fr.akiramc.shared.mode.impl.MiniGameMode;
import fr.akiramc.shared.mode.protocol.DefaultModeListener;
import fr.akiramc.shared.mode.protocol.ModeRemovePacket;
import fr.akiramc.shared.mode.protocol.ModeUpdatePacket;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerType;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeServerData;
import fr.akiramc.shared.server.bukkit.queue.QueueHandler;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientGameServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientUHCServerQueue;

public class VelocityModeListener extends DefaultModeListener {
    public VelocityModeListener(ClientModeHandler modeHandler) {
        super(modeHandler);
    }

    @IncomingPacketHandler
    @Override
    public void onRemove(ModeRemovePacket packet) {
        super.onRemove(packet);

        API.getQueueHandler().removeQueue(packet.getMode().getServiceName());
        API.getQueueHandler().removeQueue(packet.getMode().getServiceName());
    }

    @IncomingPacketHandler
    @Override
    public void onUpdate(ModeUpdatePacket packet) {
        super.onUpdate(packet);

        ClientMode mode = packet.getMode();

        if (mode instanceof ClientMiniGameMode) {
            QueueHandler queueHandler = API.getQueueHandler();

            if (mode.isQueue() && queueHandler.getQueue(mode.getServiceName()) == null) {
                queueHandler.addQueue(new ClientGameServerQueue(mode.getId(), mode.getServiceName(), true));

                for (ServerData serverData : API.getServerHandler().getServers(ServerType.BUKKIT)) {
                    if (!(serverData instanceof ModeServerData modeServerData)) {
                        continue;
                    }

                    if (!modeServerData.getGameMode().equals(mode) || modeServerData.getHostUniqueId() == null) {
                        continue;
                    }

                    queueHandler.addQueue(new ClientGameServerQueue(mode.getId(), serverData.getId(), false));
                }
            } else if (!mode.isQueue() && queueHandler.getQueue(mode.getServiceName()) != null) {
                queueHandler.removeQueue(mode.getServiceName());

                for (ServerData serverData : API.getServerHandler().getServers(ServerType.BUKKIT)) {
                    if (!(serverData instanceof ModeServerData modeServerData)) {
                        continue;
                    }

                    if (!modeServerData.getGameMode().equals(mode) || modeServerData.getHostUniqueId() == null) {
                        continue;
                    }

                    queueHandler.removeQueue(serverData.getId());
                }
            }

            return;
        }

        if (mode instanceof ClientUHCMode) {
            for (ServerData serverData : API.getServerHandler().getServers(ServerType.BUKKIT)) {
                if (!(serverData instanceof ModeServerData modeServerData)) {
                    continue;
                }

                if (!modeServerData.getGameMode().equals(mode) || modeServerData.getHostUniqueId() == null) {
                    continue;
                }

                QueueHandler queueHandler = API.getQueueHandler();

                if (mode.isQueue() && queueHandler.getQueue(serverData.getId()) == null) {
                    queueHandler.addQueue(new ClientUHCServerQueue(mode.getId(), serverData.getId()));
                } else if (!mode.isQueue() && queueHandler.getQueue(serverData.getId()) != null) {
                    queueHandler.removeQueue(serverData.getId());
                }
            }
        }
    }
}
