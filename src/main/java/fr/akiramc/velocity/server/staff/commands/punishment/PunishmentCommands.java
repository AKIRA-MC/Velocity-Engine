package fr.akiramc.velocity.server.staff.commands.punishment;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.util.CC;
import net.kyori.adventure.text.Component;

public class PunishmentCommands {
    public static void broadcastToServer(Component banMessage, ServerInfo server, VelocityEngine velocityEngine) {
        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            ServerInfo allPlayerServer = allPlayer.getCurrentServer().isPresent() ? allPlayer.getCurrentServer().get().getServerInfo() : null;
            if (server != null && server.equals(allPlayerServer)) {
                allPlayer.sendMessage(banMessage);
            } else if (velocityEngine.getClientAPI().getProfileHandler().getProfile(allPlayer.getUniqueId()).getRanks().isModerator()) {
                allPlayer.sendMessage(Component.empty().append(CC.parseText("§8[§cS§8]").append(banMessage)));
            }
        }
    }
}
