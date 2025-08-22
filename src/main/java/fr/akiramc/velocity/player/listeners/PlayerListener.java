package fr.akiramc.velocity.player.listeners;

import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.command.CommandExecuteEvent;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;
import com.velocitypowered.api.event.proxy.ProxyPingEvent;
import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import com.velocitypowered.api.proxy.server.ServerPing;
import com.velocitypowered.api.util.GameProfile;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.guild.ClientGuildHandler;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.ip.ClientIPHandler;
import fr.akiramc.shared.ip.profile.AltProfile;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.coins.ProfileCoins;
import fr.akiramc.shared.profile.modules.disguise.ClientProfileDisguise;
import fr.akiramc.shared.profile.modules.friend.ProfileFriend;
import fr.akiramc.shared.profile.modules.rank.ProfileRanks;
import fr.akiramc.shared.profile.modules.staff.ProfileStaff;
import fr.akiramc.shared.profile.modules.twofactor.TwoFactorHandler;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.protocol.impl.disguise.PlayerDisguisePacket;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.server.bukkit.impl.mode.uhc.UHCServerData;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.maintenance.MaintenanceHandler;
import fr.akiramc.velocity.maintenance.MaintenanceType;
import fr.akiramc.velocity.player.PlayerHandler;
import fr.akiramc.velocity.scheduler.Scheduler;
import fr.akiramc.velocity.util.CC;
import fr.akiramc.velocity.util.ReflectionUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.apache.commons.lang3.tuple.Pair;

import java.net.InetSocketAddress;
import java.time.*;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class PlayerListener {
    public static final int MAX_VALUE = Arrays.stream(ProtocolVersion.values())
            .map(ProtocolVersion::getProtocol)
            .max(Integer::compareTo)
            .orElse(0);
    public static final String MIN_VERSION = "1.7.x";
    public static final String MAX_VERSION = "1.18.x";

    private static final int DAILY_COINS = 20;

    private final VelocityEngine velocityEngine;

    @Subscribe
    public void onCommand(CommandExecuteEvent event) {
        String discordTimeStamp = "<t:" + System.currentTimeMillis() / 1000 + ">";
        String name = event.getCommandSource() instanceof Player player ? player.getUsername() : "Console";
        String serverName = event.getCommandSource() instanceof Player player ? player.getCurrentServer().get().getServerInfo().getName() : null;

        String serverDisplay = serverName == null ? "" : " (" + serverName + ")";
        String fullCommand = discordTimeStamp + serverDisplay + " `" + name + "` a éxécuté la commande sur le serveur: `/" + event.getCommand() + "`";
        velocityEngine.getServerHandler().getToSendDiscord().add(fullCommand);

        if (!(event.getCommandSource() instanceof Player player)) {
            return;
        }

        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        TwoFactorHandler twoFactorHandler = velocityEngine.getClientAPI().getTwoFactorHandler();
        String playerAddress = player.getRemoteAddress().getAddress().getHostAddress();

        /*if (!(event.getCommand().equals("link") || event.getCommand().startsWith("link ")) && profile.getDiscordId() == null) {
            event.setResult(CommandExecuteEvent.CommandResult.denied());
            return;
        }*/

        if (event.getCommand().equals("2fa") || (event.getCommand().startsWith("2fa ") && !event.getCommand().startsWith("2fa reset"))) {
            return;
        }

        if (!twoFactorHandler.isAuthenticated(profile.getUniqueId(), playerAddress)) {
            player.sendMessage(CC.translateOrDefault(CC.STAFF_PREFIX, player, "two_factor_auth_required", "§fTu dois t'autentifier en utilisant §6/§e2fa auth <code>§f."));
            event.setResult(CommandExecuteEvent.CommandResult.denied());
        }
    }

    @Subscribe(order = PostOrder.NORMAL)
    public void onLogin(LoginEvent event) {
        ClientAPI client = velocityEngine.getClientAPI();
        ClientProfileHandler profileHandler = client.getProfileHandler();
        ClientIPHandler ipHandler = client.getIpHandler();
        Player player = event.getPlayer();

        if (!event.getResult().isAllowed()) {
            return;
        }

        Profile profile;
        if (profileHandler.hasProfile(player.getUniqueId())) {
            profile = profileHandler.loadProfile(player.getUniqueId());
            profileHandler.getOnlineProfilesMap().put(profile.getUniqueId(), profile);

            long timeMillis = System.currentTimeMillis();

            if (profile.getLastLogin() != -1) {
                Pair<Integer, Month> currentDayWithMonth = TimeUtil.convertMillisToDateParts(timeMillis);
                Pair<Integer, Month> lastDayWithMonth = TimeUtil.convertMillisToDateParts(profile.getLastLogin());

                if (!currentDayWithMonth.equals(lastDayWithMonth)) {
                    ProfileCoins coins = profile.getCoins();
                    coins.addCoins(DAILY_COINS, true);
                }
            }

            ZoneId zone = ZoneId.of("Europe/Paris");
            long lastSeen = profile.getLastSeen();
            long now = System.currentTimeMillis();

            LocalDate lastSeenDate = Instant.ofEpochMilli(lastSeen).atZone(zone).toLocalDate();
            LocalDate nowDate = Instant.ofEpochMilli(now).atZone(zone).toLocalDate();

            if (!lastSeenDate.equals(nowDate)) {
                boolean playedYesterday = lastSeenDate.equals(nowDate.minusDays(1));
                if (playedYesterday) {
                    profile.setLoginStreak(profile.getLoginStreak() + 1);

                    new Scheduler.Builder().asTask(() ->
                                    velocityEngine.getPlayerHandler().addExperience(player.getUniqueId(), 10 * Math.min(30, profile.getLoginStreak()), "login_streak"))
                            .asLaterTask(10L).run();
                } else {
                    profile.setLoginStreak(1);
                }
            }

            profile.setLastLogin(timeMillis);
            profile.setLastSeen(timeMillis);
            if (!profile.getName().equals(player.getUsername())) {
                profile.setName(player.getUsername());
                profileHandler.getUuidToNameCache().putAsync(player.getUniqueId(), player.getUsername());
                profileHandler.getNameToUUIDCache().putAsync(player.getUsername().toLowerCase(), player.getUniqueId());
            }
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

                        velocityEngine.getLogger().info("Loaded guild " + guild.getName() + " with unique id " +
                                guild.getId().toString() + ".");
                        guildHandler.getLoadedGuildsMap().put(guild.getId(), guild);
                    });
                }
            }
        } else {
            profile = profileHandler.createProfile(player.getUniqueId(), player.getUsername(), true, player.getRemoteAddress().getAddress().getHostAddress());
        }

        String rawAddress = player.getRemoteAddress().getAddress().getHostAddress();
        String hashedAddress = API.getIpHandler().getIPHash(rawAddress);
        AltProfile altProfile;
        if (ipHandler.hasAltProfile(profile.getUniqueId())) {
            altProfile = ipHandler.loadAltProfile(profile.getUniqueId());

            if (!altProfile.getLastIp().getIp().equals(hashedAddress) || altProfile.isUnlocked()) {
                ipHandler.handleIpChange(altProfile, rawAddress);
            }
        } else {
            altProfile = ipHandler.createAltProfile(profile.getUniqueId(), rawAddress);
            ipHandler.handleIpChange(altProfile, rawAddress);
        }

        Optional<String> virtualHostString = player.getVirtualHost().map(InetSocketAddress::getHostString);
        if (virtualHostString.isPresent() && virtualHostString.get().startsWith("link.") && (profile.getDiscordId() == null || profile.getDiscordId().isEmpty())) {
            int code = (int) (Math.random() * 1000000);
            velocityEngine.getClientAPI().getProfileHandler().getDiscordCodeToUUIDCache().putAsync(code, profile.getUniqueId());
            event.setResult(ResultedEvent.ComponentResult.denied(velocityEngine.getMaintenanceHandler().getLinkMessage(code)));
            return;
        }

        ProfileRanks ranks = profile.getRanks();
        MaintenanceHandler maintenanceHandler = velocityEngine.getMaintenanceHandler();
        if (maintenanceHandler.getMaintenanceType() == MaintenanceType.SECURITY && !ranks.hasPermission(999)) {
            this.setResult(event);
            return;
        }

        boolean isWhitelistedUHCServer = velocityEngine.getClientAPI().getServerHandler().getServersData()
                .values().stream().filter(serverData -> serverData instanceof UHCServerData)
                .map(serverData -> (UHCServerData) serverData)
                .anyMatch(serverData -> serverData.isWhitelisted(player.getUsername()));
        if (maintenanceHandler.getWhitelist().contains(profile.getName().toLowerCase()) || isWhitelistedUHCServer) {
            return;
        }

        if (maintenanceHandler.getMaintenanceType() == MaintenanceType.RANK && !ranks.hasPermission(maintenanceHandler.getRank().getWeight())) {
            this.setResult(event);
        }

        int onlinePlayers = velocityEngine.getServer().getPlayerCount();
        if (onlinePlayers >= maintenanceHandler.getMaxPlayers() && !ranks.hasPermission(1)) {
            event.setResult(ResultedEvent.ComponentResult.denied(
                    Component.text(CC.translateOrDefaultText(player, "server_full_line1", "Le serveur est actuellement plein."), NamedTextColor.RED)
                            .append(Component.newline())
                            .append(Component.text(CC.translateOrDefaultText(player, "server_full_line2", "Veuillez réessayer plus tard."), NamedTextColor.RED))
                            .append(Component.newline())
                            .append(Component.newline())
                            .append(Component.text(CC.translateOrDefaultText(player, "server_full_line3", "Vous pouvez acheter un grade sur la boutique pour bypass la limite https://store.akiramc.fr"), NamedTextColor.RED))
            ));
        }
    }

    private void setResult(LoginEvent event) {
        event.setResult(ResultedEvent.ComponentResult.denied(velocityEngine.getMaintenanceHandler().getMaintenanceMessage()));
    }

    @Subscribe
    public void onChooseInitialServer(PlayerChooseInitialServerEvent event) {
        ProtocolVersion protocolVersion = event.getPlayer().getProtocolVersion();
        if (protocolVersion.lessThan(ProtocolVersion.MINECRAFT_1_8)) {
            Optional<RegisteredServer> optServer = velocityEngine.getServer().getServer("Practice-1");
            optServer.ifPresent(event::setInitialServer);
        }
    }

    @Subscribe
    public void onPostLogin(PostLoginEvent event) {
        Player player = event.getPlayer();
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());

        if (profile == null) {
            return;
        }

        Rank rank = profile.getRanks().getActiveGrant().getRank();

        List<Component> welcomeMessages = CC.translateListOrDefault(player, "welcome_message",
                " \n" +
                        " §6§LAKIRA §7▎ §fOuverture officielle\n" +
                        " \n" +
                        "  §b§lBIENVENUE\n" +
                        "   §fRavi de te revoir parmi nous ! Utilise\n" +
                        "   §fta §bboussole §fpour accéder aux jeux.\n" +
                        " \n" +
                        "  §6§lALL STARS UHC\n" +
                        "   §fDisponible en §apublic§f.\n" +
                        " \n" +
                        "  §c§lPRACTICE\n" +
                        "   §fDécouvre notre nouveau practice\n" +
                        "   §fcompétitif.\n" +
                        " ");

        for (Component message : welcomeMessages) {
            player.sendMessage(message);
        }

        API.getExecutorService().execute(() -> {
            int onlinePlayers = (int) profile.getFriends().getFriends().stream().filter(friend -> {
                boolean online = velocityEngine.getClientAPI().getServerHandler().isPlayerOnline(friend.getUniqueId());
                if (online) {
                    Optional<Player> optPlayer = velocityEngine.getServer().getPlayer(friend.getUniqueId());
                    if (optPlayer.isEmpty()) {
                        return false;
                    }

                    Player friendPlayer = optPlayer.get();
                    friendPlayer.sendMessage(CC.translate(friendPlayer, "friend_connected_notification", player.getUsername()));
                }

                return online;
            }).count();

            int requests = profile.getFriends().getFriendRequests().size();
            if (requests > 0 && onlinePlayers > 0) {

                player.sendMessage(CC.translate(player, "friends_and_requests_summary",
                        String.valueOf(onlinePlayers),
                        onlinePlayers == 1 ? "" : "s",
                        String.valueOf(requests),
                        requests == 1 ? "" : "s"));
            } else if (onlinePlayers > 0) {
                player.sendMessage(CC.translate(player, "friends_online_summary",
                        String.valueOf(onlinePlayers),
                        onlinePlayers == 1 ? "" : "s"));
            } else if (requests > 0) {
                player.sendMessage(CC.translate(player, "friend_requests_summary",
                        String.valueOf(requests),
                        requests == 1 ? "" : "s"));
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

        Player newPlayer = velocityEngine.getServer().getPlayer(player.getUniqueId()).orElse(null);
        boolean stillOnline = newPlayer != null && newPlayer.isActive();
        if (stillOnline) {
            return;
        }

        if (event.getLoginStatus() == DisconnectEvent.LoginStatus.SUCCESSFUL_LOGIN) {
            for (ProfileFriend friend : profile.getFriends().getFriends()) {
                boolean online = velocityEngine.getClientAPI().getServerHandler().isPlayerOnline(friend.getUniqueId());

                if (online) {
                    velocityEngine.getServer().getPlayer(friend.getUniqueId()).ifPresent(friendPlayer ->
                            friendPlayer.sendMessage(CC.translate(friendPlayer, "friend_disconnected_notification", player.getUsername())));
                }
            }
        }

        profile.setPlayTime(profile.getPlayTime() + (System.currentTimeMillis() - profile.getLastSeen()));
        profile.setLastSeen(System.currentTimeMillis());

        ProfileStaff staff = profile.getStaff();

        if (staff.isStaff()) {
            staff.setStaff(false);
        }

        ClientProfileDisguise profileDisguise = profile.getDisguise();
        GameProfile gameProfile = player.getGameProfile();
        ReflectionUtils.setValue(gameProfile, true, "name", profile.getName());
        UUID oldUniqueId = profileDisguise.getUniqueId();
        String oldName = profileDisguise.getName();

        profileDisguise.setDisguised(false);
        profileDisguise.setUniqueId(profile.getUniqueId());
        profileDisguise.setName(profile.getName());
        profileDisguise.setTextureValue(profile.getTextureValue());
        profileDisguise.setTextureSignature(profile.getTextureSignature());
        profileHandler.saveProfile(profile);

        if (event.getLoginStatus() == DisconnectEvent.LoginStatus.SUCCESSFUL_LOGIN) {
            ProtocolHandler protocolHandler = API.getProtocolHandler();
            protocolHandler.sendPacket(new PlayerDisguisePacket(player.getUniqueId(), oldName, oldUniqueId, oldUniqueId, profileDisguise, true));
        }
        profileHandler.saveProfile(profile);
        /* disguise end */

        // the map is <Integer, UUID> so remove the entry with the player unique id
        if (event.getLoginStatus() != DisconnectEvent.LoginStatus.CANCELLED_BY_PROXY) {
            if (profileHandler.hasCode(player.getUniqueId())) {
                profileHandler.getDiscordCodeToUUIDCache().entrySet().stream()
                        .filter(entry -> entry.getValue().equals(player.getUniqueId()))
                        .findFirst().ifPresent(codeEntry -> profileHandler.getDiscordCodeToUUIDCache().remove(codeEntry.getKey()));
            }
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

        if (protocolVersion.getProtocol() < ProtocolVersion.MINECRAFT_1_7_2.getProtocol() || protocolVersion.getProtocol() > MAX_VALUE) {
            event.setResult(PreLoginEvent.PreLoginComponentResult.denied(velocityEngine.getMaintenanceHandler().getVersionMessage(MIN_VERSION, MAX_VERSION)));
        }
    }

    @Subscribe
    public void onPing(ProxyPingEvent event) {
        MaintenanceHandler maintenanceHandler = velocityEngine.getMaintenanceHandler();

        ServerPing serverPing = event.getPing();
        ServerPing.Builder builder = serverPing.asBuilder().maximumPlayers(maintenanceHandler.getMaxPlayers());

        int protocol = serverPing.getVersion().getProtocol();
        if (protocol < ProtocolVersion.MINECRAFT_1_7_2.getProtocol() || protocol > MAX_VALUE) {
            builder.version(new ServerPing.Version(ProtocolVersion.MINECRAFT_1_8.getProtocol(), "§c" +
                    MIN_VERSION + " §8to §c" + MAX_VERSION + ""));
        } else if (maintenanceHandler.getMaintenanceType() == MaintenanceType.SECURITY || maintenanceHandler.getRank().getWeight() > 0) {
            int players = velocityEngine.getServer().getPlayerCount();
            int maxPlayers = maintenanceHandler.getMaxPlayers();
            builder.version(new ServerPing.Version(ProtocolVersion.UNKNOWN.getProtocol(), "§c... §7" + players + "§8/§7" + maxPlayers));
        }

        boolean opened = maintenanceHandler.getMaintenanceType() == MaintenanceType.RANK && maintenanceHandler.getRank().getName().equals("joueur");

        String text;
        if (!opened) {
            // Date/heure cible : 22/08 15:00 CEST
            LocalDateTime targetDate = LocalDateTime.of(2025, 8, 22, 15, 0); // Ajustez l'année si nécessaire
            ZonedDateTime targetCEST = targetDate.atZone(ZoneId.of("Europe/Paris"));
            ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Europe/Paris"));

            Duration timeLeft = Duration.between(now, targetCEST);

            if (timeLeft.isNegative() || timeLeft.isZero()) {
                text = "§a§lSERVER OPEN!";
            } else {
                long days = timeLeft.toDays();
                long hours = timeLeft.toHours() % 24;
                long minutes = timeLeft.toMinutes() % 60;
                long seconds = timeLeft.getSeconds() % 60;

                if (days > 0) {
                    text = String.format("§c§l%dd %dh %dm %ds", days, hours, minutes, seconds);
                } else if (hours > 0) {
                    text = String.format("§c§l%dh %dm %ds", hours, minutes, seconds);
                } else if (minutes > 0) {
                    text = String.format("§c§l%dm %ds", minutes, seconds);
                } else {
                    text = String.format("§c§l%ds", seconds);
                }
            }
        } else {
            text = "§3Language: §3§L/Lang";
        }

        builder.description(CC.parseText(String.join("\n", List.of(
                "        §4§l»§c§l» §e§lAKIRA " + (ClientAPI.DEV ? "DEV " : "") + "§7▎ " + text + " §4§l«§c§l«",
                "     §6§lAll Stars UHC §7▪ §c§lPractice §7▪ §9§lUHC"
        ).toArray(new String[0]))));

        event.setPing(builder.build());
    }
}
