package fr.rhodless.velocity.listeners;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.ClientAPI;
import fr.rhodless.shared.profile.ClientProfile;
import fr.rhodless.shared.profile.ClientProfileHandler;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.player.PlayerHandler;
import fr.rhodless.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;

@RequiredArgsConstructor
public class GlobalListener {
    private final VelocityEngine velocityEngine;

    @Subscribe
    public void onLogin(LoginEvent event) {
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
            Profile profile = profileHandler.createProfile(player.getUniqueId(), player.getUsername(), true);

            velocityEngine.getLogger().info("Created profile " + profile.getName() + " with success.");
        }
    }

    @Subscribe
    public void onPostLogin(PostLoginEvent event) {
        Player player = event.getPlayer();

        player.sendMessage(Component.empty());
        player.sendMessage(CC.translate(" §6§l✦ §e§lAKIRA §7§l┃ §fBienvenue §7" + player.getUsername() + " §f!"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.translate("  §9§l┃ §fDiscord : §9discord.gg/akiramc"));
        player.sendMessage(CC.translate("  §b§l┃ §fTwitter : §b@AkiraServ"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.translate("  §e§l┃ §fCommandes & informations : §6/§eaide"));
        player.sendMessage(Component.empty());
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
