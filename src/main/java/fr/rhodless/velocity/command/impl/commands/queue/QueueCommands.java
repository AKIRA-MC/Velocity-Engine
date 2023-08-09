package fr.rhodless.velocity.command.impl.commands.queue;

import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.server.bukkit.queue.impl.GameServerQueue;
import fr.rhodless.shared.server.bukkit.queue.impl.UHCServerQueue;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.annotations.Command;
import fr.rhodless.velocity.command.annotations.Param;
import fr.rhodless.velocity.player.VelocityPlayer;
import fr.rhodless.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;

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
        player.sendMessage(CC.prefix().append(Component.text("Vous avez quitté votre queue UHC")));
    }

    @Command(names = "leavegamequeue", description = "Quittez votre queue de Mini-Jeu")
    public void leaveGame(Player player) {
        GameServerQueue gameServerQueue = velocityEngine.getClientAPI().getQueueHandler().getGameQueue(player.getUniqueId());

        if (gameServerQueue == null) {
            player.sendMessage(CC.error("Vous ne faites pas parti d'une queue Mini-Jeu."));
            return;
        }

        gameServerQueue.removePlayer(player.getUniqueId());
        player.sendMessage(CC.prefix().append(Component.text("Vous avez quitté votre queue de Mini-Jeu.")));
    }
}
