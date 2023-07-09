package fr.rhodless.velocity.listeners;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.ClientAPI;
import fr.rhodless.shared.profile.ClientProfileHandler;
import fr.rhodless.shared.profile.ProfileHandler;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.player.PlayerHandler;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GlobalListener {
    private final VelocityEngine velocityEngine;

    @Subscribe
    public void onJoin(LoginEvent event) {
        ClientAPI client = velocityEngine.getClient();
        ClientProfileHandler profileHandler = client.getProfileHandler();
        Player player = event.getPlayer();

        if (profileHandler.hasProfile(player.getUniqueId())) {
            profileHandler.loadProfile(player.getUniqueId()).whenLoaded(profile -> {
                profileHandler.getOnlineProfilesMap().put(profile.getUniqueId(), profile);

                velocityEngine.getLogger().info("Loaded profile " + player.getUsername() + " with success.");
            });
        } else {
            System.out.println("Creating profile for " + player.getUsername());
            profileHandler.createProfile(player.getUniqueId(), player.getUsername(), true);
        }
    }

    @Subscribe
    public void onQuit(DisconnectEvent event) {
        Player player = event.getPlayer();

        ClientAPI client = velocityEngine.getClient();
        ClientProfileHandler profileHandler = client.getProfileHandler();
        profileHandler.getOnlineProfilesMap().remove(player.getUniqueId());

        PlayerHandler playerHandler = velocityEngine.getPlayerHandler();
        playerHandler.unregisterPlayer(player);
    }
}
