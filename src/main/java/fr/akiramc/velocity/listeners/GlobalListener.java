package fr.akiramc.velocity.listeners;

import com.velocitypowered.api.event.Continuation;
import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.command.CommandExecuteEvent;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.event.proxy.ProxyPingEvent;
import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.api.proxy.InboundConnection;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.ServerPing;
import com.velocitypowered.api.util.GameProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.guild.ClientGuildHandler;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.disguise.ProfileDisguise;
import fr.akiramc.shared.profile.modules.friend.ProfileFriend;
import fr.akiramc.shared.profile.modules.rank.ProfileGrant;
import fr.akiramc.shared.profile.modules.rank.ProfileRanks;
import fr.akiramc.shared.profile.modules.staff.ProfileStaff;
import fr.akiramc.shared.profile.modules.twofactor.TwoFactorHandler;
import fr.akiramc.shared.protocol.impl.disguise.PlayerDisguisePacket;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.maintenance.MaintenanceHandler;
import fr.akiramc.velocity.maintenance.MaintenanceType;
import fr.akiramc.velocity.player.PlayerHandler;
import fr.akiramc.velocity.util.CC;
import fr.akiramc.velocity.util.ReflectionUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.Arrays;
import java.util.UUID;

@RequiredArgsConstructor
public class GlobalListener {
    public static final int MAX_VALUE = Arrays.stream(ProtocolVersion.values())
            .map(ProtocolVersion::getProtocol)
            .max(Integer::compareTo)
            .orElse(0);
    public static final String MIN_VERSION = "1.8.x";
    public static final String MAX_VERSION = "1.18.x";

    private final VelocityEngine velocityEngine;

    @Subscribe(order = PostOrder.LAST)
    public void onPreLogin(LoginEvent event, Continuation continuation) {
        String ip = event.getPlayer().getRemoteAddress().getAddress().getHostAddress();
        ClientAPI client = velocityEngine.getClientAPI();

        client.getConnectionHandler().checkIp(event.getPlayer().getUniqueId(), ip, result -> {
            if (result.isVPN()) {
                event.setResult(ResultedEvent.ComponentResult.denied(
                        Component.text("Les VPNs et Proxys ne sont pas autorisés sur le serveur.", NamedTextColor.RED)
                                .append(Component.newline())
                                .append(Component.text("Veuillez désactiver votre VPN ou Proxy et réessayer.", NamedTextColor.GRAY))
                                .append(Component.newline())
                                .append(Component.newline())
                                .append(Component.text("Si vous pensez qu'il s'agit d'une erreur, veuillez contactez le support sur " +
                                        "https://discord.akiramc.fr.", NamedTextColor.GRAY))
                ));
            }
        });
        continuation.resume();
    }

    @Subscribe
    public void onCommand(CommandExecuteEvent event) {
        if (!(event.getCommandSource() instanceof Player player)) {
            return;
        }

        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        TwoFactorHandler twoFactorHandler = velocityEngine.getClientAPI().getTwoFactorHandler();
        String playerAddress = player.getRemoteAddress().getAddress().getHostAddress();

        if (!(event.getCommand().equals("link") || event.getCommand().startsWith("link ")) && profile.getDiscordId() == null) {
            event.setResult(CommandExecuteEvent.CommandResult.denied());
            return;
        }

        if (event.getCommand().equals("2fa") || (event.getCommand().startsWith("2fa ") && !event.getCommand().startsWith("2fa reset"))) {
            return;
        }

        if (!twoFactorHandler.isAuthenticated(profile.getUniqueId(), playerAddress)) {
            player.sendMessage(CC.error("Vous devez vous authentifier avant d'utiliser cette commande."));
            event.setResult(CommandExecuteEvent.CommandResult.denied());
        }
    }

    @Subscribe(order = PostOrder.NORMAL)
    public void onLogin(LoginEvent event) {
        ClientAPI client = velocityEngine.getClientAPI();
        ClientProfileHandler profileHandler = client.getProfileHandler();
        Player player = event.getPlayer();

        if (!event.getResult().isAllowed()) {
            return;
        }

        Profile profile;
        if (profileHandler.hasProfile(player.getUniqueId())) {
            profile = profileHandler.loadProfile(player.getUniqueId());
            profileHandler.getOnlineProfilesMap().put(profile.getUniqueId(), profile);

            profile.setLastSeen(System.currentTimeMillis());
            if (!profile.getName().equals(player.getUsername())) {
                profile.setName(player.getUsername());
                profileHandler.getUuidToNameCache().putAsync(player.getUniqueId(), player.getUsername().toLowerCase());
                profileHandler.getNameToUUIDCache().putAsync(player.getUsername().toLowerCase(), player.getUniqueId());
            }
            if (profile.setNewIp(player.getRemoteAddress().getAddress().getHostAddress())) {
                profileHandler.forceSaveProfile(profile);
            } else {
                profileHandler.saveProfile(profile);
            }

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

                        velocityEngine.getLogger().info("Loaded guild " + guild.getName() + " with unique id " +
                                guild.getId().toString() + ".");
                        guildHandler.getLoadedGuildsMap().put(guild.getId(), guild);
                    });
                }
            }
        } else {
            profile = profileHandler.createProfile(player.getUniqueId(), player.getUsername(), true,
                    player.getRemoteAddress().getAddress().getHostAddress());
        }

        ProfileRanks ranks = profile.getRanks();
        MaintenanceHandler maintenanceHandler = velocityEngine.getMaintenanceHandler();
        if (maintenanceHandler.getMaintenanceType() == MaintenanceType.SECURITY && !ranks.hasPermission(999)) {
            this.setResult(event);
            return;
        }

        if (maintenanceHandler.getWhitelist().contains(profile.getName().toLowerCase())) {
            return;
        }

        if (maintenanceHandler.getMaintenanceType() == MaintenanceType.RANK && !ranks.hasPermission(maintenanceHandler.getRank().getWeight())) {
            this.setResult(event);
        }

        int onlinePlayers = velocityEngine.getServer().getPlayerCount();
        if (onlinePlayers >= maintenanceHandler.getMaxPlayers() && !ranks.hasPermission(1)) {
            event.setResult(ResultedEvent.ComponentResult.denied(
                    Component.text("Le serveur est actuellement plein.", NamedTextColor.RED)
                            .append(Component.newline())
                            .append(Component.text("Veuillez réessayer plus tard.", NamedTextColor.RED))
                            .append(Component.newline())
                            .append(Component.newline())
                            .append(Component.text("Vous pouvez acheter un grade sur la boutique pour bypass la limite " +
                                    "https://store.akiramc.fr", NamedTextColor.RED))
            ));
        }
    }

    private void setResult(LoginEvent event) {
        event.setResult(ResultedEvent.ComponentResult.denied(
                Component.text("Le serveur est actuellement en maintenance.", NamedTextColor.RED)
                        .append(Component.newline())
                        .append(Component.text("Veuillez réessayer plus tard.", NamedTextColor.RED))
                        .append(Component.newline())
                        .append(Component.newline())
                        .append(Component.text("Si vous pensez qu'il s'agit d'une erreur, veuillez contactez le support sur " +
                                "https://discord.gg/akiramc", NamedTextColor.RED))
        ));
    }

    @Subscribe
    public void onPostLogin(PostLoginEvent event) {
        Player player = event.getPlayer();
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());

        if (profile == null) {
            return;
        }

        Rank rank = profile.getRanks().getActiveGrant().getRank();

        player.sendMessage(Component.empty());
        player.sendMessage(CC.fromLegacy(" §6§l✦ §e§lAKIRA §7§l┃ §fBienvenue §7" + rank.getPrefix() + (rank.isSpaceAfterPrefix() ? " " : "") +
                player.getUsername() + " §f!"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.fromLegacy("  §9§l┃ §fDiscord: §9discord.gg/akiramc"));
        player.sendMessage(CC.fromLegacy("  §b§l┃ §fTwitter: §b@AkiraServ"));
        player.sendMessage(Component.empty());
        player.sendMessage(CC.fromLegacy("  §e§l┃ §fCommandes & informations: §6/§eaide"));
        player.sendMessage(Component.empty());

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
                                            .append(Component.text(" vient de se ", NamedTextColor.WHITE))
                                            .append(Component.text("connecter", NamedTextColor.GREEN))
                                            .append(Component.text(".", NamedTextColor.WHITE))));
                        }

                        return online;
                    })
                    .count();
            if (onlinePlayers > 0) {
                player.sendMessage(CC.prefix()
                        .append(Component.text("Vous avez un total de ", NamedTextColor.WHITE))
                        .append(Component.text(onlinePlayers, NamedTextColor.GREEN))
                        .append(Component.text(" ami" + (onlinePlayers == 1 ? "" : "s") + " en ligne.", NamedTextColor.WHITE))
                        .build());
            }

            long warns = API.getPunishmentHandler().getPunishments(profile.getUniqueId())
                    .stream()
                    .filter(punishment -> punishment.getPlayer().equals(profile.getUniqueId()))
                    .filter(punishment -> !punishment.isValid())
                    .filter(punishment -> punishment.getType() == PunishmentType.WARN)
                    .count();

            if (warns > 0) {
                player.sendMessage(CC.prefix()
                        .append(Component.text("Vous avez un total de ", NamedTextColor.WHITE))
                        .append(Component.text(warns, NamedTextColor.RED))
                        .append(Component.text(" avertissement" + (warns == 1 ? "" : "s") + " actifs.", NamedTextColor.WHITE))
                        .build());
            }

            ProfileGrant activeGrant = profile.getRanks().getActiveGrant();
            if (activeGrant.getRank().isModerator()) {
                int totalReports = velocityEngine.getClientAPI().getReportHandler().getReports().size();
                if (totalReports > 0) {
                    player.sendMessage(CC.prefix()
                            .append(Component.text("Vous avez un total de ", NamedTextColor.WHITE))
                            .append(Component.text(totalReports, NamedTextColor.RED))
                            .append(Component.text(" signalement" + (totalReports == 1 ? "" : "s") + " en attente.", NamedTextColor.WHITE))
                            .build());
                }
            }

            String lastGameServer = profile.getLastGameServer();
            if (lastGameServer != null) {
                velocityEngine.getClientAPI().getServerHandler().getServers().stream()
                        .filter(server -> server.getServerId().equals(lastGameServer))
                        .findFirst().ifPresent(serverData -> {
                            player.sendMessage(CC.prefix()
                                    .append(Component.text("Vous vous êtes déconnecté du serveur ", NamedTextColor.WHITE))
                                    .append(Component.text(serverData.getName(), NamedTextColor.RED))
                                    .append(Component.text(".", NamedTextColor.WHITE))
                                    .build());
                            player.sendMessage(CC.prefix()
                                    .append(Component.text("Pour vous reconnecter, utilisez la commande ", NamedTextColor.WHITE))
                                    .append(Component.text("/rejoindre", NamedTextColor.RED))
                                    .append(Component.text(".", NamedTextColor.WHITE))
                                    .build());
                        });
            }
        });
    }

    @Subscribe(order = PostOrder.EARLY)
    public void onStaffChat(PlayerChatEvent event) {
        String message = event.getMessage();
        Player player = event.getPlayer();

        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());

        if (profile == null || !profile.getRanks().isModerator()) {
            return;
        }

        if (!message.startsWith("@")) {
            return;
        }

        velocityEngine.getStaffHandler().chat(player, message.replaceFirst("@", ""));

        event.setResult(PlayerChatEvent.ChatResult.denied());
    }

    @Subscribe
    @SneakyThrows
    public void onQuit(DisconnectEvent event) {
        Player player = event.getPlayer();

        ClientAPI client = velocityEngine.getClientAPI();
        ClientProfileHandler profileHandler = client.getProfileHandler();

        ClientProfile profile = (ClientProfile) profileHandler.getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        boolean stillOnline = velocityEngine.getServer().getAllPlayers().stream()
                .filter(target -> target.getUniqueId().equals(player.getUniqueId()))
                .anyMatch(InboundConnection::isActive);
        if (stillOnline) {
            return;
        }

        if (event.getLoginStatus() == DisconnectEvent.LoginStatus.SUCCESSFUL_LOGIN) {
            for (ProfileFriend friend : profile.getFriends().getFriends()) {
                boolean online = velocityEngine.getClientAPI().getServerHandler().isPlayerOnline(friend.getUniqueId());

                if (online) {
                    velocityEngine.getServer().getPlayer(friend.getUniqueId()).ifPresent(friendPlayer ->
                            friendPlayer.sendMessage(CC.prefix(NamedTextColor.DARK_PURPLE)
                                    .append(Component.text("Ami ", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD))
                                    .append(Component.text("» ", NamedTextColor.GRAY))
                                    .append(Component.text(player.getUsername(), NamedTextColor.LIGHT_PURPLE))
                                    .append(Component.text(" vient de se ", NamedTextColor.WHITE))
                                    .append(Component.text("déconnecter", NamedTextColor.RED))
                                    .append(Component.text(".", NamedTextColor.WHITE))));
                }
            }
        }

        profile.setPlayTime(profile.getPlayTime() + (System.currentTimeMillis() - profile.getLastSeen()));
        profile.setLastSeen(System.currentTimeMillis());

        ProfileStaff staff = profile.getStaff();

        if (staff.isStaff()) {
            staff.setStaff(false);
        }

        /* disguise start */
        ProfileDisguise disguise = profile.getDisguise();
        disguise.setDisguised(false);

        String name = disguise.getName();
        UUID uniqueId = disguise.getUniqueId();

        GameProfile gameProfile = player.getGameProfile();
        ReflectionUtils.setValue(gameProfile, true, "name", profile.getName());

        API.getProtocolHandler().sendPacket(new PlayerDisguisePacket(player.getUniqueId(), name, uniqueId,
                null, null, -1, -1));
        profileHandler.saveProfile(profile);
        /* disguise end */

        // the map is <Integer, UUID> so remove the entry with the player unique id
        if (profileHandler.hasCode(player.getUniqueId())) {
            profileHandler.getDiscordCodeToUUIDCache().entrySet().stream()
                    .filter(entry -> entry.getValue().equals(player.getUniqueId()))
                    .findFirst().ifPresent(codeEntry -> profileHandler.getDiscordCodeToUUIDCache().remove(codeEntry.getKey()));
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
    }

    @Subscribe
    public void onPreLogin(PreLoginEvent event) {
        ProtocolVersion protocolVersion = event.getConnection().getProtocolVersion();

        if (protocolVersion.getProtocol() < 47 || protocolVersion.getProtocol() > MAX_VALUE) {
            event.setResult(PreLoginEvent.PreLoginComponentResult.denied(
                    Component.text("Vous ne pouvez que vous connecter de la version " + MIN_VERSION + " à " + MAX_VERSION + ".", NamedTextColor.RED)
                            .append(Component.newline())
                            .append(Component.text("Veuillez changer de version et réessayer.", NamedTextColor.GRAY))
                            .append(Component.newline())
                            .append(Component.newline())
                            .append(Component.text("Si vous pensez qu'il s'agit d'une erreur, veuillez contactez le " +
                                    "support sur https://discord.gg/akiramc", NamedTextColor.GRAY))
            ));
        }
    }

    @Subscribe
    public void onPing(ProxyPingEvent event) {
        MaintenanceHandler maintenanceHandler = velocityEngine.getMaintenanceHandler();

        ServerPing serverPing = event.getPing();
        ServerPing.Builder builder = serverPing.asBuilder().maximumPlayers(maintenanceHandler.getMaxPlayers());

        int protocol = serverPing.getVersion().getProtocol();
        if (protocol < 47 || protocol > MAX_VALUE) {
            builder.version(new ServerPing.Version(ProtocolVersion.MINECRAFT_1_8.getProtocol(), "§c" +
                    MIN_VERSION + " §8à §c" + MAX_VERSION + " uniquement"));
        } else if (maintenanceHandler.getMaintenanceType() == MaintenanceType.SECURITY || maintenanceHandler.getRank().getWeight() > 0) {
            builder.version(new ServerPing.Version(ProtocolVersion.UNKNOWN.getProtocol(), "§cMaintenance"));
        }

        event.setPing(builder.build());
    }
}
