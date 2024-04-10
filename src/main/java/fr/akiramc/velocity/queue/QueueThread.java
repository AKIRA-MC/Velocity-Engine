package fr.akiramc.velocity.queue;

import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.server.ServerHandler;
import fr.akiramc.shared.server.bukkit.impl.game.GameServerData;
import fr.akiramc.shared.server.bukkit.impl.game.MiniGameGameMode;
import fr.akiramc.shared.server.bukkit.impl.game.MiniGameGameState;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCServerData;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCStatus;
import fr.akiramc.shared.server.bukkit.queue.QueueHandler;
import fr.akiramc.shared.server.bukkit.queue.QueuePlayer;
import fr.akiramc.shared.server.bukkit.queue.ServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientGameServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.ClientUHCServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.GameServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.UHCServerQueue;
import fr.akiramc.shared.server.protocol.queue.QueueUpdatePacket;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.util.action.ActionBarValue;
import fr.akiramc.velocity.util.scheduler.Scheduler;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class QueueThread extends Thread {

    private final VelocityEngine velocityEngine;
    private final ClientAPI api;
    private final QueueHandler queueHandler;
    private final ServerHandler serverHandler;

    public QueueThread(VelocityEngine velocityEngine, ClientAPI api) {
        super("Akira - Queue Thread");

        this.velocityEngine = velocityEngine;
        this.api = api;
        this.queueHandler = api.getQueueHandler();
        this.serverHandler = api.getServerHandler();

        for (MiniGameGameMode gameMode : MiniGameGameMode.values()) {
            queueHandler.addQueue(new ClientGameServerQueue(gameMode.getServiceName()));
        }

        this.start();
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            for (QueuePlayer player : queueHandler.getQueues().stream().map(ServerQueue::getPlayers).flatMap(Collection::stream).toList()) {
                /*Component actionBar = getPlayerActionBar(player.getUniqueId());

                if (actionBar == null) {
                    continue;
                }

                VelocityEngine.getInstance().getServer().getPlayer(player.getUniqueId())
                        .ifPresent(velocityPlayer -> velocityPlayer.sendActionBar(actionBar));*/

                List<ActionBarValue> actionBars = getActionBars(player.getUniqueId());

                if(actionBars.isEmpty()){
                    continue;
                }

                velocityEngine.getServer().getPlayer(player.getUniqueId())
                        .ifPresent(velocityPlayer -> {
                            for (ActionBarValue actionBar : actionBars) {
                                velocityEngine.getActionBarHandler().addActionBarValue(velocityPlayer, actionBar);
                            }
                        });
            }

            for (GameServerQueue queue : queueHandler.getGameQueues()) {
                if (queue.shouldCreateServer()) {
                    ClientGameServerQueue clientQueue = (ClientGameServerQueue) queue;

                    if (clientQueue.isServerInCreation()) {
                        continue;
                    }

                    clientQueue.setServerInCreation(true);

                    api.getServerHandler().createServer(clientQueue.getId(), (port, serverName) ->
                            new Scheduler.Builder()
                                    .asTimerTask(20L)
                                    .addSupplierCanceller(() -> serverHandler.getServer(port) != null, () ->
                                            clientQueue.setServerInCreation(false))
                                    .run());
                }

                if (queue.getPlayers().isEmpty()) {
                    continue;
                }

                String sendTo = null;
                for (GameServerData server : queue.getServers()) {
                    if (server.getGameState() != MiniGameGameState.WAITING && server.getGameState() != MiniGameGameState.STARTING) {
                        continue;
                    }

                    if (server.getOnlinePlayers() >= server.getMaxPlayers()) {
                        continue;
                    }

                    if(server.isHostedGame()){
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

            for (UHCServerQueue queue : queueHandler.getUHCQueues()) {
                UHCServerData server = queue.getServerData();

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

                        if (!server.getHostUniqueId().equals(player.getUniqueId())
                                && !containsIgnoreCase(server.getWhitelist(), player.getName())) {
                            continue;
                        }

                        serverHandler.sendPlayer(player.getUniqueId(), server.getId());
                        queue.removePlayer(player.getUniqueId());
                    }

                    continue;
                }

                if ((server.getStatus() == UHCStatus.STARTING || server.getStatus() == UHCStatus.WAITING)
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
            List<ClientUHCServerQueue> uhcQueues = queueHandler.getUHCQueues().stream().map(queue -> (ClientUHCServerQueue) queue).toList();

            api.getProtocolHandler().sendPacket(new QueueUpdatePacket(gameQueues, uhcQueues));

            try {
                sleep(550L);
            } catch (InterruptedException ignored) {
            }
        }
    }

    private Component getPlayerActionBar(UUID uuid) {
        StringBuilder text = new StringBuilder();
        for (ServerQueue queue : queueHandler.getQueues(uuid)) {
            String group = queue.getId();
            if (queue instanceof GameServerQueue) {
                group = MiniGameGameMode.getGameMode(group).getCustomName();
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

    private List<ActionBarValue> getActionBars(UUID uuid) {
        List<ActionBarValue> values = new ArrayList<>();
        for (ServerQueue queue : queueHandler.getQueues(uuid)) {

            String group = queue.getId();
            if (queue instanceof GameServerQueue) {
                group = MiniGameGameMode.getGameMode(group).getCustomName();
            }

            int position = queue.getPosition(uuid);
            int size = queue.getSize();

            values.add(new ActionBarValue(queue.getId(), "§e§l" + group + " §fPosition §a" + position + "§f/§a" + size));
        }
        return values;
    }

    private boolean containsIgnoreCase(Collection<String> list, String string) {
        return list.stream().anyMatch(s -> s.equalsIgnoreCase(string));
    }
}
