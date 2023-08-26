package fr.akiramc.velocity.listeners;

import com.velocitypowered.api.event.Continuation;
import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.guild.ClientGuildHandler;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.player.PlayerHandler;
import fr.akiramc.velocity.player.VelocityPlayer;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
public class GlobalListener {
    private final VelocityEngine velocityEngine;

    @Subscribe(order = PostOrder.LAST)
    public void onPreLogin(LoginEvent event, Continuation continuation) {
        String ip = event.getPlayer().getRemoteAddress().getAddress().getHostAddress();
        ClientAPI client = velocityEngine.getClientAPI();

        API.getExecutorService().execute(() -> {
            client.getAntiVPNHandler().checkIp(event.getPlayer().getUniqueId(), ip, result -> {
                if (result.isVPN()) {
                    event.setResult(ResultedEvent.ComponentResult.denied(
                            Component.text("Les VPNs et Proxys ne sont pas autorisés sur le serveur.", NamedTextColor.RED)
                                    .append(Component.newline())
                                    .append(Component.text("Veuillez désactiver votre VPN ou Proxy et réessayer.", NamedTextColor.GRAY))
                                    .append(Component.newline())
                                    .append(Component.newline())
                                    .append(Component.text("Si vous pensez qu'il s'agit d'une erreur, veuillez contactez le support sur https://discord.akiramc.fr.", NamedTextColor.GRAY))
                    ));
                }
            });
            continuation.resume();
        });
    }

    @Subscribe
    public void onChat(PlayerChatEvent event) {
        Player player = event.getPlayer();
        VelocityPlayer velocityPlayer = velocityEngine.getPlayerHandler().getPlayer(player);

        long muteExpirationDate = velocityPlayer.getExpirationDate();
        String reason = velocityPlayer.getReason();
        if (reason != null && muteExpirationDate != -1L) {
            if (System.currentTimeMillis() >= muteExpirationDate) {
                velocityPlayer.setReason(null);
                velocityPlayer.setExpirationDate(-1L);
                return;
            }

            event.setResult(PlayerChatEvent.ChatResult.denied());
            player.sendMessage(CC.prefix()
                    .append(Component.text("Vous êtes actuellement mute pour ", NamedTextColor.WHITE))
                    .append(Component.text(reason, NamedTextColor.RED))
                    .append(Component.text(" pendant ", NamedTextColor.WHITE))
                    .append(Component.text(TimeUtil.compactedDuration(muteExpirationDate - System.currentTimeMillis()), NamedTextColor.RED))
                    .append(Component.text(".", NamedTextColor.WHITE))
                    .build());
        }
    }

    @Subscribe(order = PostOrder.NORMAL)
    public void onLogin(LoginEvent event, Continuation continuation) {
        ClientAPI client = velocityEngine.getClientAPI();
        ClientProfileHandler profileHandler = client.getProfileHandler();
        Player player = event.getPlayer();

        if (!event.getResult().isAllowed()) {
            return;
        }

        API.getExecutorService().execute(() -> {
            if (profileHandler.hasProfile(player.getUniqueId())) {
                Profile profile = profileHandler.loadProfile(player.getUniqueId());
                profileHandler.getOnlineProfilesMap().put(profile.getUniqueId(), profile);

                velocityEngine.getLogger().info("Loaded profile " + player.getUsername() + " with success.");

                profile.setLastSeen(System.currentTimeMillis());
                if (!profile.getName().equals(player.getUsername())) {
                    profile.setName(player.getUsername());
                }
                profile.setNewIp(player.getRemoteAddress().getAddress().getHostAddress());
                profileHandler.saveProfile(profile);

                // load guild
                ClientGuildHandler guildHandler = velocityEngine.getClientAPI().getGuildHandler();

                if (profile.getGuildId() != null) {
                    if (guildHandler.getLoadedGuilds().stream().noneMatch(guild -> guild.getId().equals(profile.getGuildId()))) {
                        guildHandler.loadGuild(profile.getGuildId(), guild -> {
                            if (guild == null) {
                                profile.setGuildId(null);
                                profileHandler.saveProfile(profile);
                                return;
                            }

                            velocityEngine.getLogger().info("Loaded guild " + guild.getName() + " with unique id " + guild.getId().toString() + ".");
                            guildHandler.getLoadedGuildsMap().put(guild.getId(), guild);
                        });
                    }
                }
            } else {
                System.out.println("Creating profile for " + player.getUsername());
                Profile profile = profileHandler.createProfile(player.getUniqueId(), player.getUsername(), true, player.getRemoteAddress().getAddress().getHostAddress());

                velocityEngine.getLogger().info("Created profile " + profile.getName() + " with success.");
            }

            continuation.resume();
        });
    }

    @Subscribe
    public void onPostLogin(PostLoginEvent event, Continuation continuation) {
        Player player = event.getPlayer();

        player.sendMessage(Component.empty());
        player.sendMessage(CC.fromLegacy(" §6§l✦ §e§lAKIRA §7§l┃ §fBienvenue §7" + player.getUsername() + " §f!"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.fromLegacy("  §9§l┃ §fDiscord : §9discord.gg/akiramc"));
        player.sendMessage(CC.fromLegacy("  §b§l┃ §fTwitter : §b@AkiraServ"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.fromLegacy("  §e§l┃ §fCommandes & informations : §6/§eaide"));
        player.sendMessage(Component.empty());

        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        API.getExecutorService().execute(() -> {
            if (!profile.getFriends().getFriendRequests().isEmpty()) {
                player.sendMessage(CC.prefix()
                        .append(Component.text("Vous avez un total de ", NamedTextColor.WHITE))
                        .append(Component.text(profile.getFriends().getFriendRequests().size(), NamedTextColor.RED))
                        .append(Component.text(" demande(s) d'ami.", NamedTextColor.WHITE))
                        .build());
            }

            int onlinePlayers = (int) profile.getFriends().getFriends().stream()
                    .filter(friend -> {
                        boolean online = velocityEngine.getClientAPI().getServerHandler().isPlayerOnline(friend.getUniqueId());
                        if (online) {
                            velocityEngine.getServer().getPlayer(friend.getUniqueId()).ifPresent(friendPlayer ->
                                    friendPlayer.sendMessage(CC.prefix(NamedTextColor.DARK_PURPLE)
                                            .append(Component.text("Ami ", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD))
                                            .append(Component.text("» ", NamedTextColor.GRAY))
                                            .append(Component.text(player.getUsername(), NamedTextColor.LIGHT_PURPLE))
                                            .append(Component.text(" vient de se connecter.", NamedTextColor.WHITE))));
                        }

                        return online;
                    })
                    .count();
            if (onlinePlayers > 0) {
                player.sendMessage(CC.prefix()
                        .append(Component.text("Vous avez un total de ", NamedTextColor.WHITE))
                        .append(Component.text(onlinePlayers, NamedTextColor.GREEN))
                        .append(Component.text(" ami(s) en ligne.", NamedTextColor.WHITE))
                        .build());
            }
            continuation.resume();
        });
    }

    @Subscribe
    public void onQuit(DisconnectEvent event, Continuation continuation) {
        Player player = event.getPlayer();

        ClientAPI client = velocityEngine.getClientAPI();
        ClientProfileHandler profileHandler = client.getProfileHandler();

        ClientProfile profile = (ClientProfile) profileHandler.getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        API.getExecutorService().execute(() -> {
            profile.setPlayTime(profile.getPlayTime() + (System.currentTimeMillis() - profile.getLastSeen()));
            profile.setLastSeen(System.currentTimeMillis());
            profileHandler.saveProfile(profile);

            if (profile.getDiscordId() != null) {
                // the map is <Integer, UUID> so remove the entry with the player unique id
                profileHandler.getDiscordCodeToUUIDCache().entrySet().removeIf(entry -> entry.getValue().equals(player.getUniqueId()));
            }
            velocityEngine.getClientAPI().getMongoHandler().getProfileCollection().saveProfile(profile).subscribe();

            profileHandler.getOnlineProfilesMap().remove(profile.getUniqueId());

            PlayerHandler playerHandler = velocityEngine.getPlayerHandler();
            playerHandler.unregisterPlayer(player);

            Guild guild = profile.getGuild();
            if (guild != null) {
                if (guild.getMembers().stream().filter(member -> !member.getUniqueId().equals(player.getUniqueId()))
                        .noneMatch(member -> velocityEngine.getServer().getPlayer(member.getUniqueId()).isPresent())) {
                    velocityEngine.getLogger().info("Unloaded guild " + guild.getName() + " with unique id " + guild.getId().toString() + ".");
                    velocityEngine.getClientAPI().getGuildHandler().getLoadedGuildsMap().remove(guild.getId());
                }
            }
            continuation.resume();
        });
    }
}
