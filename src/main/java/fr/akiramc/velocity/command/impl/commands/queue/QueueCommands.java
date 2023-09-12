package fr.akiramc.velocity.command.impl.commands.queue;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.server.bukkit.queue.impl.GameServerQueue;
import fr.akiramc.shared.server.bukkit.queue.impl.UHCServerQueue;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class QueueCommands {
    private final VelocityEngine velocityEngine;

    @Command(names = "leaveuhcqueue", description = "Quittez votre queue UHC")
    public void leaveUhc(Player player) {
        UHCServerQueue uhcServerQueue = velocityEngine.getClientAPI().getQueueHandler().getUHCQueue(player.getUniqueId());

        if (uhcServerQueue == null) {
            player.sendMessage(CC.error("Vous ne faites pas parti d'une queue UHC."));
            return;
        }

        uhcServerQueue.removePlayer(player.getUniqueId());
        player.sendMessage(CC.error("Vous avez quitté votre queue UHC"));
    }

    @Command(names = "leavegamequeue", description = "Quittez votre queue de Mini-Jeu")
    public void leaveGame(Player player) {
        GameServerQueue gameServerQueue = velocityEngine.getClientAPI().getQueueHandler().getGameQueue(player.getUniqueId());

        if (gameServerQueue == null) {
            player.sendMessage(CC.error("Vous ne faites pas parti d'une queue Mini-Jeu."));
            return;
        }

        gameServerQueue.removePlayer(player.getUniqueId());
        player.sendMessage(CC.error("Vous avez quitté votre queue de Mini-Jeu."));
    }
}
