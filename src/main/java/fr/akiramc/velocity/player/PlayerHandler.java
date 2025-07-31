package fr.akiramc.velocity.player;

import com.velocitypowered.api.event.EventManager;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.server.protocol.send.SendPlayerPacket;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.CommandHandler;
import fr.akiramc.velocity.player.commands.*;
import fr.akiramc.velocity.player.listeners.PermissionListener;
import fr.akiramc.velocity.player.listeners.PlayerListener;
import fr.akiramc.velocity.protocol.send.SendPlayerListener;
import fr.akiramc.velocity.util.CC;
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
        //commandHandler.registerCommandWithSubCommands(new GuildCommand(velocityEngine));
        commandHandler.registerCommandWithSubCommands(new IgnoreCommand(velocityEngine));
        commandHandler.registerCommands(new LinkCommand(velocityEngine));
        commandHandler.registerCommands(new MessageCommands(velocityEngine));

        EventManager eventManager = velocityEngine.getServer().getEventManager();
        eventManager.register(velocityEngine, new PlayerListener(velocityEngine));
        eventManager.register(velocityEngine, new PermissionListener(velocityEngine));

        ProtocolHandler protocolHandler = velocityEngine.getClientAPI().getProtocolHandler();
        protocolHandler.registerAdapter(SendPlayerPacket.class, new SendPlayerListener(velocityEngine));
    }

    public VelocityPlayer getPlayer(Player player) {
        return players.computeIfAbsent(player.getUniqueId(), _ -> new VelocityPlayer(velocityEngine, player));
    }

    public VelocityPlayer getPlayer(UUID uniqueId) {
        return players.get(uniqueId);
    }

    public void unregisterPlayer(Player player) {
        players.remove(player.getUniqueId());
    }

    public void addExperience(UUID uniqueId, int amount, String... keyReasons) {
        API.getProfileHandler().loadProfile(uniqueId, profile -> {
            StringBuilder reasons = new StringBuilder();
            for (String keyReason : keyReasons) {
                if (!reasons.isEmpty()) {
                    reasons.append(" §8& §a");
                }
                reasons.append(API.getTranslationHandler().getTranslation(profile, keyReason));
            }

            String message = API.getTranslationHandler().getTranslation(profile, "player_added_experience", String.valueOf(amount), reasons.toString());

            velocityEngine.getServer().getPlayer(uniqueId).ifPresent(player -> player.sendMessage(CC.parseText(message)));
            profile.getLevel().addExperience(amount);
        });
    }
}
