package fr.akiramc.velocity.player;

import com.velocitypowered.api.event.EventManager;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.server.protocol.send.SendPlayerPacket;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.CommandHandler;
import fr.akiramc.velocity.player.commands.*;
import fr.akiramc.velocity.player.listeners.PermissionListener;
import fr.akiramc.velocity.player.listeners.PlayerListener;
import fr.akiramc.velocity.player.listeners.PunishmentListener;
import fr.akiramc.velocity.protocol.send.SendPlayerListener;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class PlayerHandler {
    private final VelocityEngine velocityEngine;
    private final Map<UUID, VelocityPlayer> players = new HashMap<>();

    public PlayerHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        CommandHandler commandHandler = velocityEngine.getCommandHandler();
        commandHandler.registerCommandWithSubCommands(new FriendCommand(velocityEngine));
        commandHandler.registerCommandWithSubCommands(new GuildCommand(velocityEngine));
        commandHandler.registerCommandWithSubCommands(new IgnoreCommand(velocityEngine));
        commandHandler.registerCommands(new LinkCommand(velocityEngine));
        commandHandler.registerCommands(new MessageCommands(velocityEngine));

        EventManager eventManager = velocityEngine.getServer().getEventManager();
        eventManager.register(velocityEngine, new PlayerListener(velocityEngine));
        eventManager.register(velocityEngine, new PunishmentListener(velocityEngine));
        eventManager.register(velocityEngine, new PermissionListener(velocityEngine));

        ProtocolHandler protocolHandler = velocityEngine.getClientAPI().getProtocolHandler();
        protocolHandler.registerAdapter(SendPlayerPacket.class, new SendPlayerListener(velocityEngine));
    }

    public VelocityPlayer getPlayer(Player player) {
        if (!players.containsKey(player.getUniqueId())) {
            players.put(player.getUniqueId(), new VelocityPlayer(player));
        }

        return players.get(player.getUniqueId());
    }

    public void unregisterPlayer(Player player) {
        players.remove(player.getUniqueId());
    }
}
