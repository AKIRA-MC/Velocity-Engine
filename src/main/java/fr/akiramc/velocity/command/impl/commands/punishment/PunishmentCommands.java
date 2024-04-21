package fr.akiramc.velocity.command.impl.commands.punishment;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.CommandHandler;
import fr.akiramc.velocity.command.impl.commands.punishment.list.BanCommand;
import fr.akiramc.velocity.command.impl.commands.punishment.list.KickCommand;
import fr.akiramc.velocity.command.impl.commands.punishment.list.MuteCommand;
import fr.akiramc.velocity.command.impl.commands.punishment.list.WarnCommand;
import fr.akiramc.velocity.util.CC;
import net.kyori.adventure.text.Component;

public class PunishmentCommands {
    public PunishmentCommands(VelocityEngine velocityEngine) {
        CommandHandler commandHandler = velocityEngine.getCommandHandler();

        commandHandler.registerCommands(new BanCommand(velocityEngine));
        commandHandler.registerCommands(new MuteCommand(velocityEngine));
        commandHandler.registerCommands(new KickCommand(velocityEngine));
        commandHandler.registerCommands(new WarnCommand(velocityEngine));
    }

    public static void broadcastToServer(Component banMessage, Player player, VelocityEngine velocityEngine) {
        ServerInfo serverInfo = player.getCurrentServer().isPresent() ? player.getCurrentServer().get().getServerInfo() : null;
        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            ServerInfo allPlayerServer = allPlayer.getCurrentServer().isPresent() ? allPlayer.getCurrentServer().get().getServerInfo() : null;
            if (serverInfo != null && serverInfo.equals(allPlayerServer)) {
                allPlayer.sendMessage(banMessage);
            } else if (velocityEngine.getClientAPI().getProfileHandler().getProfile(allPlayer.getUniqueId()).getRanks().isModerator()) {
                allPlayer.sendMessage(Component.empty().append(CC.fromLegacy("§8[§cS§8]").append(banMessage)));
            }
        }
    }
}
