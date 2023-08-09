package fr.rhodless.velocity.queue;

import fr.rhodless.shared.ClientAPI;
import fr.rhodless.shared.server.ServerHandler;
import fr.rhodless.shared.server.bukkit.impl.game.GameServerData;
import fr.rhodless.shared.server.bukkit.impl.game.MiniGameGameMode;
import fr.rhodless.shared.server.bukkit.impl.game.MiniGameGameState;
import fr.rhodless.shared.server.bukkit.impl.uhc.UHCServerData;
import fr.rhodless.shared.server.bukkit.queue.QueueHandler;
import fr.rhodless.shared.server.bukkit.queue.QueuePlayer;
import fr.rhodless.shared.server.bukkit.queue.ServerQueue;
import fr.rhodless.shared.server.bukkit.queue.impl.ClientGameServerQueue;
import fr.rhodless.shared.server.bukkit.queue.impl.ClientUHCServerQueue;
import fr.rhodless.shared.server.bukkit.queue.impl.GameServerQueue;
import fr.rhodless.shared.server.bukkit.queue.impl.UHCServerQueue;
import fr.rhodless.shared.server.protocol.queue.QueueUpdatePacket;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.util.scheduler.Scheduler;
import net.kyori.adventure.text.Component;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class QueueThread extends Thread {

    private final ClientAPI api;
    private final QueueHandler queueHandler;
    private final ServerHandler serverHandler;

    public QueueThread(ClientAPI api) {
        super("Akira - Queue Thread");

        this.api = api;
        this.queueHandler = api.getQueueHandler();
        this.serverHandler = api.getServerHandler();

        for (MiniGameGameMode gameMode : MiniGameGameMode.values()) {
            queueHandler.addQueue(new ClientGameServerQueue(gameMode.getServiceName()));
        }

        this.setDaemon(true);
        this.start();
    }

    public void stopThread() {
        this.interrupt();
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            for (QueuePlayer player : queueHandler.getQueues().stream().map(ServerQueue::getPlayers).flatMap(Collection::stream).toList()) {
                Component actionBar = getPlayerActionBar(player.getUuid());

                if (actionBar == null) {
                    continue;
                }

                VelocityEngine.getInstance().getServer().getPlayer(player.getUuid())
                        .ifPresent(velocityPlayer -> velocityPlayer.sendActionBar(actionBar));
            }

            for (GameServerQueue queue : queueHandler.getGameQueues()) {
                if (queue.shouldCreateServer()) {
                    ClientGameServerQueue clientQueue = (ClientGameServerQueue) queue;

                    if (clientQueue.isServerInCreation()) {
                        continue;
                    }

                    clientQueue.setServerInCreation(true);

                    api.getServerHandler().createServer(clientQueue.getId(), (port, serverName) -> {
                        new Scheduler.Builder()
                                .asTimerTask(20L)
                                .addSupplierCanceller(() -> serverHandler.getServer(port) != null, () -> clientQueue.setServerInCreation(false))
                                .run();
                    });
                }

                String sendTo = null;
                for (GameServerData server : queue.getServers()) {
                    if (server.getGameState() != MiniGameGameState.WAITING && server.getGameState() != MiniGameGameState.STARTING) {
                        continue;
                    }

                    if (server.getOnlinePlayers() >= server.getMaxPlayers()) {
                        continue;
                    }

                    if (queue.getPlayers().isEmpty()) {
                        continue;
                    }

                    sendTo = server.getId();
                    break;
                }

                QueuePlayer player = queue.getPlayers().poll();

                if (player != null && sendTo != null) {
                    serverHandler.sendPlayer(player.getUuid(), sendTo);
                }
            }

            for (UHCServerQueue queue : queueHandler.getUHCQueues()) {
                UHCServerData server = queue.getServerData();

                if (server == null) {
                    queueHandler.getQueues().remove(queue);
                    continue;
                }

                if (server.isWhitelisted()) {
                    for (QueuePlayer player : queue.getPlayers()) {
                        if (!server.getWhitelist().contains(player.getName())) {
                            continue;
                        }


                        serverHandler.sendPlayer(player.getUuid(), server.getId());
                        queue.removePlayer(player.getUuid());
                    }

                    continue;
                }

                if (server.getOnlinePlayers() >= server.getMaxPlayers()) {
                    continue;
                }

                if (queue.getPlayers().isEmpty()) {
                    continue;
                }

                QueuePlayer player = queue.getPlayers().poll();

                if (player != null) {
                    serverHandler.sendPlayer(player.getUuid(), server.getId());
                }
            }

            List<ClientGameServerQueue> gameQueues = queueHandler.getGameQueues().stream().map(queue -> (ClientGameServerQueue) queue).toList();
            List<ClientUHCServerQueue> uhcQueues = queueHandler.getUHCQueues().stream().map(queue -> (ClientUHCServerQueue) queue).toList();

            api.getProtocolHandler().sendPacket(new QueueUpdatePacket(gameQueues, uhcQueues));

            try {
                sleep(10 * 50L);
            } catch (InterruptedException ignored) {}
        }
    }

    private Component getPlayerActionBar(UUID uuid) { // TODO: Rendre mieux
        switch (queueHandler.getQueues(uuid).size()) {
            case 0 -> {
                return null;
            }
            case 1 -> {
                ServerQueue queue = queueHandler.getQueues(uuid).get(0);

                if (queue instanceof GameServerQueue gameQueue) {
                    String group = gameQueue.getId();
                    MiniGameGameMode gameMode = MiniGameGameMode.getGameMode(group);
                    return Component.text("§6Queue §8» §7Mini-jeu §e" + gameMode.getCustomName() + " §7- §e" + queue.getPosition(uuid) + "§7/§8" + queue.getSize());
                } else if (queue instanceof UHCServerQueue uhcQueue) {
                    return Component.text("§6Queue §8» §7" + uhcQueue.getId() + " §7- §e" + queue.getPosition(uuid) + "§7/§8" + queue.getSize());
                } else {
                    return null;
                }
            }
            case 2 -> {
                UHCServerQueue uhcQueue = queueHandler.getUHCQueue(uuid);
                GameServerQueue gameQueue = queueHandler.getGameQueue(uuid);

                String group = gameQueue.getId();
                MiniGameGameMode gameMode  = MiniGameGameMode.getGameMode(group);
                return Component.text("§6Queue §8» §7" + uhcQueue.getId() + " §7- §e" + uhcQueue.getPosition(uuid) + "§7/§8" + uhcQueue.getSize() +
                        " §8| §7Mini-jeu §e" + gameMode.getCustomName() + " §7- §e" + gameQueue.getPosition(uuid) + "§7/§8" + gameQueue.getSize());
            }
        }

        return null;
    }
}
