package fr.akiramc.velocity.server;

import com.hazelcast.map.IMap;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.guild.ClientGuild;
import fr.akiramc.shared.guild.ClientGuildHandler;
import fr.akiramc.shared.mongo.MongoHandler;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.practice.name.ProfileNameColor;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.shared.punishment.ClientPunishment;
import fr.akiramc.shared.punishment.ClientPunishmentHandler;
import fr.akiramc.shared.server.ClientServerData;
import fr.akiramc.shared.server.protocol.update.ServerCreatePacket;
import fr.akiramc.shared.server.protocol.update.ServerDeletePacket;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.CommandHandler;
import fr.akiramc.velocity.protocol.update.ServerCreateListener;
import fr.akiramc.velocity.protocol.update.ServerDeleteListener;
import fr.akiramc.velocity.server.commands.CoinsCommand;
import fr.akiramc.velocity.server.commands.GrantCommand;
import fr.akiramc.velocity.server.commands.HostsCommand;
import fr.akiramc.velocity.server.commands.RankCommand;
import fr.akiramc.velocity.server.disguise.VelocityDisguiseHandler;
import fr.akiramc.velocity.server.mode.VelocityModeHandler;
import lombok.Getter;
import lombok.Setter;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@Setter
public class ServerHandler {
    private final VelocityEngine velocityEngine;

    private final VelocityDisguiseHandler disguiseHandler;
    private final VelocityModeHandler modeHandler;

    private final List<String> toSendDiscord = new ArrayList<>();

    public ServerHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;
        this.disguiseHandler = new VelocityDisguiseHandler(velocityEngine);
        this.modeHandler = new VelocityModeHandler(velocityEngine);

        this.loadProfiles();
        this.loadNameColors();
        this.loadGuilds();
        this.loadPunishments();

        this.registerCommands();
        this.registerPackets();
        this.registerDefaultServers();
    }

    private void loadProfiles() {
        ClientAPI clientAPI = velocityEngine.getClientAPI();
        ClientProfileHandler profileHandler = clientAPI.getProfileHandler();
        MongoHandler mongoHandler = clientAPI.getMongoHandler();
        String defaultHead = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDM2YTc2MjQ2M" +
                "Dc2NDlkMWJlNzQ3MTlhNmViNTIwMDIzYjY3ZDVjYTRkYjkzY2Y1MGQ0MmVhNWE3MTVkNjNiIn19fQ==";

        clientAPI.getStatisticsHandler().getStatisticsMap().clear();
        profileHandler.getPlayersCache().clear();
        profileHandler.getNameToUUIDCache().clear();
        profileHandler.getUuidToNameCache().clear();
        profileHandler.getNameToTextureCache().clear();
        profileHandler.getDiscordToUUIDCache().clear();

        long start = System.currentTimeMillis();
        mongoHandler.getProfileCollection().findAll(ClientProfile.class).subscribe(profile -> {
            String name = profile.getName();
            UUID uuid = profile.getUniqueId();
            long lastSeen = profile.getLastSeen();
            String texture = profile.getTextureValue();
            String discordId = profile.getDiscordId();

            profileHandler.getNameToUUIDCache().putAsync(name.toLowerCase(), uuid);
            profileHandler.getUuidToNameCache().putAsync(uuid, name);
            profileHandler.getNameToTextureCache().put(name.toLowerCase(), texture == null ? defaultHead : texture);
            if (discordId != null) {
                profileHandler.getDiscordToUUIDCache().putAsync(discordId, uuid);
            }

            // if he was seen the last 48 hours, we add him to the cache
            if (lastSeen > System.currentTimeMillis() - (48 * 60 * 60 * 1000)) {
                profileHandler.getPlayersCache().put(uuid, profile);
            }
        }, Throwable::printStackTrace, () -> System.out.println("Took " + (System.currentTimeMillis() - start) + "ms to load all the profiles"));
    }

    private void loadNameColors() {
        ClientAPI clientAPI = velocityEngine.getClientAPI();
        ClientProfileHandler profileHandler = clientAPI.getProfileHandler();

        profileHandler.getProfileColors().clear();
        profileHandler.getNameColorCollection().findAll(ProfileNameColor.class).subscribe(profileNameColor ->
                profileHandler.getProfileColors().put(profileNameColor.getUniqueId(), profileNameColor.getColor()));
    }

    private void loadGuilds() {
        ClientAPI clientAPI = velocityEngine.getClientAPI();
        ClientGuildHandler guildHandler = clientAPI.getGuildHandler();
        MongoHandler mongoHandler = clientAPI.getMongoHandler();

        guildHandler.getGuilds().clear();
        guildHandler.getNameToId().clear();

        mongoHandler.getGuildCollection().findAll(ClientGuild.class).subscribe(clientGuild -> {
            IMap<UUID, ClientGuild> map = guildHandler.getGuilds();
            map.put(clientGuild.getId(), clientGuild);
            guildHandler.getNameToId().put(clientGuild.getName().toLowerCase(), clientGuild.getId());
        });
    }

    private void loadPunishments() {
        ClientPunishmentHandler punishmentHandler = velocityEngine.getClientAPI().getPunishmentHandler();
        MongoHandler mongoHandler = velocityEngine.getClientAPI().getMongoHandler();

        punishmentHandler.getPunishments().clear();
        mongoHandler.getPunishmentsCollection().findAll(ClientPunishment.class).subscribe(punishment -> {
            UUID player = punishment.getPlayer();
            List<ClientPunishment> playerPunishments = punishmentHandler.getPunishments().get(player);
            if (playerPunishments == null) {
                playerPunishments = new ArrayList<>();
            }

            playerPunishments.add(punishment);
            punishmentHandler.getPunishments().put(player, playerPunishments);
        });
    }

    private void registerCommands() {
        CommandHandler commandHandler = velocityEngine.getCommandHandler();

        commandHandler.registerCommandWithSubCommands(new GrantCommand(velocityEngine));
        commandHandler.registerCommandWithSubCommands(new RankCommand(velocityEngine));
        commandHandler.registerCommandWithSubCommands(new CoinsCommand(velocityEngine));
        commandHandler.registerCommandWithSubCommands(new HostsCommand(velocityEngine));

    }

    private void registerPackets() {
        ProtocolHandler protocolHandler = velocityEngine.getClientAPI().getProtocolHandler();
        ClientAPI clientAPI = velocityEngine.getClientAPI();

        protocolHandler.registerAdapter(ServerCreatePacket.class, new ServerCreateListener(velocityEngine));
        protocolHandler.registerAdapter(ServerDeletePacket.class, new ServerDeleteListener(clientAPI.getServerHandler(), velocityEngine));
    }

    private void registerDefaultServers() {
        ServerInfo buildServer = new ServerInfo("Build", InetSocketAddress.createUnresolved("127.0.0.1", 25501));
        ProxyServer server = velocityEngine.getServer();
        server.registerServer(buildServer);

        server.getScheduler().buildTask(velocityEngine, () -> {
            for (ClientServerData serverData : velocityEngine.getClientAPI().getServerHandler().getServersData().values()) {

                if (server.getServer(serverData.getId()).isPresent()) {
                    continue;
                }

                ServerInfo serverInfo = new ServerInfo(serverData.getId(), InetSocketAddress.createUnresolved(serverData.getIp(), serverData.getPort()));
                server.registerServer(serverInfo);
            }
        }).delay(1, TimeUnit.SECONDS).schedule();
    }
}
