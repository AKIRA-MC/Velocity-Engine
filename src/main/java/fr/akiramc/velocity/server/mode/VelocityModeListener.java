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
import fr.akiramc.shared.server.bukkit.queue.ClientQueueHandler;
import fr.akiramc.shared.server.bukkit.queue.QueueHandler;
import fr.akiramc.shared.server.bukkit.queue.QueuePlayer;
import fr.akiramc.shared.server.bukkit.queue.ServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientGameServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.GameServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.HostServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ModeServerQueue;
import fr.akiramc.velocity.VelocityEngine;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;

import java.util.UUID;

public class VelocityModeListener extends DefaultModeListener {
    private final VelocityEngine velocityEngine;

    public VelocityModeListener(VelocityEngine velocityEngine, ClientModeHandler modeHandler) {
        super(modeHandler);
        this.velocityEngine = velocityEngine;
    }

    @IncomingPacketHandler
    @Override
    public void onRemove(ModeRemovePacket packet) {
        super.onRemove(packet);

        ClientMode mode = packet.getMode();

        QueueHandler queueHandler = API.getQueueHandler();

        for (ServerQueue queue : queueHandler.getQueues()) {
            if (!(queue instanceof ModeServerQueue modeServerQueue)) {
                continue;
            }

            if (modeServerQueue.getModeId().equals(mode.getId())) {
                queueHandler.removeQueue(queue.getId());
            }
        }
    }

    @IncomingPacketHandler
    @Override
    public void onUpdate(ModeUpdatePacket packet) {
        super.onUpdate(packet);

        ClientMode mode = packet.getMode();

        ClientQueueHandler queueHandler = velocityEngine.getClientAPI().getQueueHandler();
        GameServerQueue queue = queueHandler.getQueues().stream()
                .filter(serverQueue -> serverQueue instanceof GameServerQueue gameServerQueue && gameServerQueue.getModeId().equals(mode.getId()))
                .map(serverQueue -> (GameServerQueue) serverQueue)
                .findFirst()
                .orElse(null);

        if (queue == null) {
            queue = new ClientGameServerQueue(mode.getId(), mode.getServiceName());
            queueHandler.addQueue(queue);
        }

        for (ServerQueue serverQueue : queueHandler.getQueueMap().values()) {
            if (!(serverQueue instanceof ModeServerQueue modeServerQueue)) {
                continue;
            }

            if (mode.getId().equals(modeServerQueue.getModeId()) && !mode.isQueue()) {

                if (serverQueue instanceof HostServerQueue) {
                    queueHandler.removeQueue(serverQueue.getId());
                }

                for (QueuePlayer queuePlayer : modeServerQueue.getPlayers()) {
                    queue.removePlayer(queuePlayer.getUniqueId());
                }
            }
        }
    }
}
