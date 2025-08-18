package fr.akiramc.velocity.queue.commands;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.server.bukkit.queue.impl.GameServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.HostServerQueue;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class QueueCommands {
    private final VelocityEngine velocityEngine;

    @Command(names = "quit", description = "Quitter votre queue")
    public void leaveQueue(Player player) {
        GameServerQueue gameServerQueue = velocityEngine.getClientAPI().getQueueHandler().getGameQueue(player.getUniqueId());
        HostServerQueue hostServerQueue = velocityEngine.getClientAPI().getQueueHandler().getHostQueue(player.getUniqueId());

        if (gameServerQueue != null) {
            gameServerQueue.removePlayer(player.getUniqueId());
        } else if (hostServerQueue != null) {
            hostServerQueue.removePlayer(player.getUniqueId());
        }

        player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "queue_left_global"));
    }
}
