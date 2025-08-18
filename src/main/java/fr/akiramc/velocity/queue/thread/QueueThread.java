package fr.akiramc.velocity.queue.thread;

import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.mode.impl.MiniGameMode;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.server.ClientServerHandler;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeServerData;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeStatus;
import fr.akiramc.shared.server.bukkit.impl.mode.game.GameServerData;
import fr.akiramc.shared.server.bukkit.queue.QueueHandler;
import fr.akiramc.shared.server.bukkit.queue.QueuePlayer;
import fr.akiramc.shared.server.bukkit.queue.ServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientGameServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientHostServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.GameServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.HostServerQueue;
import fr.akiramc.shared.server.protocol.queue.QueueUpdatePacket;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.scheduler.Scheduler;
import net.kyori.adventure.text.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class QueueThread {
    private final VelocityEngine velocityEngine;
    private final QueueHandler queueHandler;
    private final ClientServerHandler serverHandler;

    public QueueThread(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;
        this.queueHandler = velocityEngine.getClientAPI().getQueueHandler();
        this.serverHandler = velocityEngine.getClientAPI().getServerHandler();

        for (Mode mode : API.getModeHandler().getModes()) {
            if (mode instanceof MiniGameMode && mode.isQueue()) {
                queueHandler.addQueue(new ClientGameServerQueue(mode.getId(), mode.getServiceName()));
            }
        }

        serverHandler.getClientAPI().getExecutorService().scheduleAtFixedRate(this::run, 0, 550, TimeUnit.MILLISECONDS);
    }

    public void run() {
        for (QueuePlayer player : queueHandler.getQueues().stream().map(ServerQueue::getPlayers).flatMap(Collection::stream).toList()) {
            Component actionBar = getPlayerActionBar(player.getUniqueId());

            if (actionBar == null) {
                continue;
            }

            velocityEngine.getServer().getPlayer(player.getUniqueId()).ifPresent(velocityPlayer -> velocityPlayer.sendActionBar(actionBar));
        }

        for (GameServerQueue queue : queueHandler.getGameQueues()) {
            if (queue.shouldCreateServer()) {
                ClientGameServerQueue clientQueue = (ClientGameServerQueue) queue;

                if (clientQueue.isServerInCreation()) {
                    continue;
                }

                clientQueue.setServerInCreation(true);

                velocityEngine.getClientAPI().getServerHandler().createServer(clientQueue.getId(), Map.of("mode-id", queue.getModeId().toLowerCase()),
                        (host, port, _) -> new Scheduler.Builder().asTimerTask(20L).addSupplierCanceller(() ->
                                serverHandler.getServer(host, port) != null, () -> clientQueue.setServerInCreation(false)).run());
            }

            if (queue.getPlayers().isEmpty()) {
                continue;
            }

            String sendTo = null;
            for (GameServerData server : queue.getServers()) {
                if (server.getStatus() != ModeStatus.WAITING && server.getStatus() != ModeStatus.STARTING) {
                    continue;
                }

                if (server.getOnlinePlayers() >= server.getMaxPlayers() || server.isPrivateServer()) {
                    continue;
                }

                sendTo = server.getId();
                break;
            }

            if (sendTo == null) {
                continue;
            }

            QueuePlayer player = queue.pollPlayer();

            if (player != null) {
                serverHandler.sendPlayer(player.getUniqueId(), sendTo);
            }
        }

        for (HostServerQueue queue : queueHandler.getHostQueues()) {
            ModeServerData server = queue.getServerData();

            if (server == null) {
                queueHandler.removeQueue(queue.getId());
                continue;
            }

            if (server.isWhitelisted()) {
                for (QueuePlayer player : queue.getPlayers()) {
                    if (server.getPlayers().contains(player.getUniqueId())) {
                        serverHandler.sendPlayer(player.getUniqueId(), server.getId());
                        queue.removePlayer(player.getUniqueId());
                        continue;
                    }

                    if (server.getHostUniqueId() == null) {
                        continue;
                    }

                    Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
                    boolean whitelisted = server.isWhitelisted(player.getName())
                            || (profile != null && server.isWhitelisted(profile.getDisplayName()));
                    if (!server.getHostUniqueId().equals(player.getUniqueId()) && !whitelisted) {
                        continue;
                    }

                    serverHandler.sendPlayer(player.getUniqueId(), server.getId());
                    queue.removePlayer(player.getUniqueId());
                }

                continue;
            }

            if ((server.getStatus() == ModeStatus.STARTING || server.getStatus() == ModeStatus.WAITING)
                    && server.getOnlinePlayers() >= server.getMaxPlayers()) {
                continue;
            }

            if (queue.getPlayers().isEmpty()) {
                continue;
            }

            QueuePlayer player = queue.pollPlayer();
            if (player != null) {
                serverHandler.sendPlayer(player.getUniqueId(), server.getId());
            }
        }

        List<ClientGameServerQueue> gameQueues = queueHandler.getGameQueues().stream().map(queue -> (ClientGameServerQueue) queue).toList();
        List<ClientHostServerQueue> hostQueues = queueHandler.getHostQueues().stream().map(queue -> (ClientHostServerQueue) queue).toList();

        velocityEngine.getClientAPI().getProtocolHandler().sendPacket(new QueueUpdatePacket(gameQueues, hostQueues));
    }

    private Component getPlayerActionBar(UUID uuid) {
        StringBuilder text = new StringBuilder();
        for (ServerQueue queue : queueHandler.getQueues(uuid)) {
            String group = queue.getId();
            if (queue instanceof GameServerQueue gameServerQueue) {
                Mode mode = API.getModeHandler().getMode(gameServerQueue.getModeId());
                group = mode.getName();
            } else if (queue instanceof HostServerQueue hostServerQueue) {
                group = hostServerQueue.getServerData().getId();
            }

            int position = queue.getPosition(uuid);
            int size = queue.getSize();

            if (!text.isEmpty()) {
                text.append(" §8§l┃ ");
            }

            text.append("§f§l(§6§l!§f§l) §bQueue: §e").append(group).append(". §bPosition: §e").append(position).append("§7/§e").append(size);
        }

        return text.isEmpty() ? null : Component.text(text.toString());
    }
}
