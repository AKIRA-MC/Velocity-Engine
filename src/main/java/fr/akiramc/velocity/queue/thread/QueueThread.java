package fr.akiramc.velocity.queue.thread;

import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.mode.impl.MiniGameMode;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.server.ClientServerHandler;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeStatus;
import fr.akiramc.shared.server.bukkit.impl.mode.game.GameServerData;
import fr.akiramc.shared.server.bukkit.impl.mode.uhc.UHCServerData;
import fr.akiramc.shared.server.bukkit.queue.QueueHandler;
import fr.akiramc.shared.server.bukkit.queue.QueuePlayer;
import fr.akiramc.shared.server.bukkit.queue.ServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientGameServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientUHCServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.GameServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.UHCServerQueue;
import fr.akiramc.shared.server.protocol.queue.QueueUpdatePacket;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.scheduler.Scheduler;
import net.kyori.adventure.text.Component;

import java.util.*;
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
            if (mode instanceof MiniGameMode) {
                queueHandler.addQueue(new ClientGameServerQueue(mode.getId(), mode.getServiceName(), true));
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

                velocityEngine.getClientAPI().getServerHandler().createServer(clientQueue.getId(), Map.of("mode-id", queue.getModeId().toLowerCase()), (port, serverName) ->
                        new Scheduler.Builder().asTimerTask(20L).addSupplierCanceller(() ->
                                serverHandler.getServer(port) != null, () -> clientQueue.setServerInCreation(false)).run());
            }

            if (queue.getPlayers().isEmpty()) {
                continue;
            }

            String sendTo = null;
            for (GameServerData server : queue.getServers()) {
                if (server.getHostUniqueId() == null) {
                    if (server.getStatus() != ModeStatus.WAITING && server.getStatus() != ModeStatus.STARTING) {
                        continue;
                    }

                    if (server.getOnlinePlayers() >= server.getMaxPlayers()) {
                        continue;
                    }

                    sendTo = server.getId();
                    break;
                } else {
                    if (server.isWhitelisted()) {
                        for (QueuePlayer player : queue.getPlayers()) {
                            if (server.getPlayers().contains(player.getUniqueId())) {
                                serverHandler.sendPlayer(player.getUniqueId(), server.getId());
                                queue.removePlayer(player.getUniqueId());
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

                    QueuePlayer player = queue.pollPlayer();
                    if (player != null) {
                        serverHandler.sendPlayer(player.getUniqueId(), server.getId());
                    }
                }
            }

            if (sendTo == null) {
                continue;
            }

            QueuePlayer player = queue.pollPlayer();

            if (player != null) {
                serverHandler.sendPlayer(player.getUniqueId(), sendTo);
            }
        }

        for (UHCServerQueue queue : queueHandler.getUHCQueues()) {
            UHCServerData server = queue.getServerData();

            if (server == null) {
                queueHandler.removeQueue(queue.getId());
                continue;
            }
        }

        List<ClientGameServerQueue> gameQueues = queueHandler.getGameQueues().stream().map(queue -> (ClientGameServerQueue) queue).toList();
        List<ClientUHCServerQueue> uhcQueues = queueHandler.getUHCQueues().stream().map(queue -> (ClientUHCServerQueue) queue).toList();

        velocityEngine.getClientAPI().getProtocolHandler().sendPacket(new QueueUpdatePacket(gameQueues, uhcQueues));
    }

    private Component getPlayerActionBar(UUID uuid) {
        StringBuilder text = new StringBuilder();
        for (ServerQueue queue : queueHandler.getQueues(uuid)) {
            String group = queue.getId();
            if (queue instanceof GameServerQueue) {
                for (Mode mode : API.getModeHandler().getModes()) {
                    if (mode.getServiceName().equals(group) && mode instanceof MiniGameMode) {
                        group = mode.getName();
                        break;
                    }
                }
            }

            int position = queue.getPosition(uuid);
            int size = queue.getSize();

            if (!text.isEmpty()) {
                text.append(" §8§l┃ ");
            }

            text.append("§e§l").append(group).append(" §8» §fPosition §a").append(position).append("§f/§a").append(size);
        }

        return text.isEmpty() ? null : Component.text(text.toString());
    }
}
