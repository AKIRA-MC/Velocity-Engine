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

import java.util.Optional;

public class PunishmentCommands {
    public static void registerCommands(VelocityEngine velocityEngine, CommandHandler commandHandler) {
        commandHandler.registerCommands(new BanCommand(velocityEngine));
        commandHandler.registerCommands(new MuteCommand(velocityEngine));
        commandHandler.registerCommands(new KickCommand(velocityEngine));
        commandHandler.registerCommands(new WarnCommand(velocityEngine));
    }

    public static void broadcastToServer(Component banMessage, ServerInfo server, VelocityEngine velocityEngine) {
        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            ServerInfo allPlayerServer = allPlayer.getCurrentServer().isPresent() ? allPlayer.getCurrentServer().get().getServerInfo() : null;
            if (server != null && server.equals(allPlayerServer)) {
                allPlayer.sendMessage(banMessage);
            } else if (velocityEngine.getClientAPI().getProfileHandler().getProfile(allPlayer.getUniqueId()).getRanks().isModerator()) {
                allPlayer.sendMessage(Component.empty().append(CC.fromLegacy("§8[§cS§8]").append(banMessage)));
            }
        }
    }
}
