package fr.akiramc.velocity;

import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.inject.Inject;
import com.hazelcast.map.IMap;
import com.velocitypowered.api.event.EventManager;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Dependency;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.connection.ClientConnectionHandler;
import fr.akiramc.shared.guild.ClientGuild;
import fr.akiramc.shared.guild.ClientGuildHandler;
import fr.akiramc.shared.mongo.MongoHandler;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.protocol.impl.disguise.PlayerDisguisePacket;
import fr.akiramc.shared.protocol.impl.staff.StaffBroadcastPacket;
import fr.akiramc.shared.punishment.ClientPunishment;
import fr.akiramc.shared.punishment.ClientPunishmentHandler;
import fr.akiramc.shared.server.ClientServerData;
import fr.akiramc.shared.server.protocol.queue.AddPlayerGameQueuePacket;
import fr.akiramc.shared.server.protocol.queue.AddPlayerUHCQueuePacket;
import fr.akiramc.shared.server.protocol.queue.QueueCreatePacket;
import fr.akiramc.shared.server.protocol.queue.RemovePlayerQueuePacket;
import fr.akiramc.shared.server.protocol.send.SendPlayerPacket;
import fr.akiramc.shared.server.protocol.update.ServerCreatePacket;
import fr.akiramc.shared.server.protocol.update.ServerDeletePacket;
import fr.akiramc.velocity.command.CommandHandler;
import fr.akiramc.velocity.server.disguise.DisguiseCommand;
import fr.akiramc.velocity.command.impl.commands.ip.IpsCommand;
import fr.akiramc.velocity.command.impl.commands.link.LinkCommand;
import fr.akiramc.velocity.command.impl.commands.message.MessageCommands;
import fr.akiramc.velocity.command.impl.commands.moderation.ModerationCommands;
import fr.akiramc.velocity.command.impl.commands.punishment.PunishmentCommands;
import fr.akiramc.velocity.command.impl.commands.queue.QueueCommands;
import fr.akiramc.velocity.command.impl.subcommands.*;
import fr.akiramc.velocity.server.disguise.VelocityDisguiseListener;
import fr.akiramc.velocity.server.generation.GenerationHandler;
import fr.akiramc.velocity.listeners.GlobalListener;
import fr.akiramc.velocity.listeners.PermissionListener;
import fr.akiramc.velocity.listeners.PunishmentListener;
import fr.akiramc.velocity.listeners.QueueListener;
import fr.akiramc.velocity.maintenance.MaintenanceHandler;
import fr.akiramc.velocity.player.PlayerHandler;
import fr.akiramc.velocity.protocol.send.SendPlayerListener;
import fr.akiramc.velocity.protocol.staff.StaffBroadcastListener;
import fr.akiramc.velocity.protocol.update.ServerCreateListener;
import fr.akiramc.velocity.protocol.update.ServerDeleteListener;
import fr.akiramc.velocity.queue.QueueProtocolListener;
import fr.akiramc.velocity.queue.QueueThread;
import fr.akiramc.velocity.server.staff.StaffHandler;
import fr.akiramc.velocity.server.updater.BroadcastThread;
import fr.akiramc.velocity.server.updater.MuteUpdaterThread;
import fr.akiramc.velocity.server.updater.NetworkUpdaterThread;
import fr.akiramc.velocity.util.concurrent.CombinedExecutor;
import fr.akiramc.velocity.server.scheduler.EngineSchedulerHandler;
import lombok.Getter;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

@Getter
@Plugin(id = "velocityengine", name = "VelocityEngine", version = "1.0", authors = {"Rhodless"}, dependencies = {
        @Dependency(id = "dependency")
})
public class VelocityEngine {
    @Getter
    private static VelocityEngine instance;

    private final ClientAPI clientAPI;
    private final ProxyServer server;
    private final Logger logger;
    private final StaffHandler staffHandler;

    private final ListeningScheduledExecutorService executorService;
    private final PlayerHandler playerHandler;
    private final CommandHandler commandHandler;
    private final MaintenanceHandler maintenanceHandler;
    private final GenerationHandler generationHandler;

    private EngineSchedulerHandler schedulerHandler;
    private QueueThread queueThread;

    @Inject
    public VelocityEngine(ProxyServer server, Logger logger) {
        instance = this;

        API.setImplementation(this.clientAPI = new ClientAPI(InetAddress.getLoopbackAddress().getHostAddress(),
                server.getBoundAddress().getPort(), logger));

        this.server = server;
        this.logger = logger;

        this.executorService = MoreExecutors.listeningDecorator(new CombinedExecutor("Velocity-Engine"));
        this.playerHandler = new PlayerHandler(this);
        this.commandHandler = new CommandHandler(this);
        this.staffHandler = new StaffHandler(this);
        this.maintenanceHandler = new MaintenanceHandler(this);
        this.generationHandler = new GenerationHandler(this);

        this.loadProfiles();
        this.loadGuilds();
        this.loadWhitelistedIPs();
        this.loadPunishments();
    }

    private void loadProfiles() {
        ClientAPI clientAPI = this.getClientAPI();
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

            // if he was seen the last 24 hours, we add him to the cache
            if (lastSeen > System.currentTimeMillis() - 86400000) {
                profileHandler.getPlayersCache().put(uuid, profile);
            }
        });
    }

    private void loadGuilds() {
        ClientAPI clientAPI = this.getClientAPI();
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

    private void loadWhitelistedIPs() {
        ClientConnectionHandler antiVPNHandler = clientAPI.getConnectionHandler();
        MongoHandler mongoHandler = clientAPI.getMongoHandler();

        mongoHandler.getWhitelistedIPsCollection().findAll().map(document -> document.get("_id")).subscribe(o -> {
            String id = (String) o;

            antiVPNHandler.getWhitelistedIps().put(id, true);
        });
    }

    private void loadPunishments() {
        ClientPunishmentHandler punishmentHandler = clientAPI.getPunishmentHandler();
        MongoHandler mongoHandler = clientAPI.getMongoHandler();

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

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        this.registerListeners();
        this.registerCommands();
        this.registerPackets();
        this.registerDefaultServers();

        new NetworkUpdaterThread(this);
        new MuteUpdaterThread(this);
        new BroadcastThread(this);

        this.schedulerHandler = new EngineSchedulerHandler(this);
        this.queueThread = new QueueThread(clientAPI);
    }

    private void registerDefaultServers() {
        ServerInfo buildServer = new ServerInfo("Build", InetSocketAddress.createUnresolved("127.0.0.1", 25501));
        server.registerServer(buildServer);

        server.getScheduler().buildTask(this, () -> {
            for (ClientServerData serverData : clientAPI.getServerHandler().getServersData().values()) {
                ServerInfo serverInfo = new ServerInfo(serverData.getId(), InetSocketAddress.createUnresolved(serverData.getIp(), serverData.getPort()));
                server.registerServer(serverInfo);
            }
        }).delay(1, TimeUnit.SECONDS).schedule();
    }

    private void registerListeners() {
        EventManager eventManager = this.server.getEventManager();

        server.getCommandManager().unregister("server");
        server.getCommandManager().unregister("velocity");
        server.getCommandManager().unregister("glist");
        server.getCommandManager().unregister("shutdown");

        eventManager.register(this, new GlobalListener(this));
        eventManager.register(this, new PunishmentListener(this));
        eventManager.register(this, new QueueListener(clientAPI.getQueueHandler()));
        eventManager.register(this, new PermissionListener(this));
    }

    private void registerCommands() {
        commandHandler.registerCommandWithSubCommands(new RankCommand(this));
        commandHandler.registerCommandWithSubCommands(new GrantCommand(this));
        commandHandler.registerCommandWithSubCommands(new FriendCommand(this));
        commandHandler.registerCommandWithSubCommands(new IgnoreCommand(this));
        commandHandler.registerCommandWithSubCommands(new AntiVPNCommand(this));
        commandHandler.registerCommandWithSubCommands(new GuildCommand(this));
        commandHandler.registerCommandWithSubCommands(new RankCommand(this));
        commandHandler.registerCommandWithSubCommands(new CoinsCommand(this));
        commandHandler.registerCommandWithSubCommands(new HostsCommand(this));
        commandHandler.registerCommandWithSubCommands(new PrestigeCommand(this));
        commandHandler.registerCommandWithSubCommands(new MaintenanceCommand(this));

        commandHandler.registerCommands(new MessageCommands(this));
        commandHandler.registerCommands(new LinkCommand(this));
        commandHandler.registerCommands(new QueueCommands(this));
        commandHandler.registerCommands(new IpsCommand(this));
        commandHandler.registerCommands(new ModerationCommands(this));
        commandHandler.registerCommands(new DisguiseCommand(this));
        PunishmentCommands.registerCommands(this, commandHandler);
    }

    private void registerPackets() {
        clientAPI.getProtocolHandler().registerAdapter(StaffBroadcastPacket.class, new StaffBroadcastListener(this));
        clientAPI.getProtocolHandler().registerAdapter(SendPlayerPacket.class, new SendPlayerListener(this));
        clientAPI.getProtocolHandler().registerAdapter(PlayerDisguisePacket.class, new VelocityDisguiseListener(this, clientAPI.getProfileHandler()));

        clientAPI.getProtocolHandler().registerAdapter(ServerCreatePacket.class, new ServerCreateListener(this));
        clientAPI.getProtocolHandler().registerAdapter(ServerDeletePacket.class, new ServerDeleteListener(clientAPI.getServerHandler(), this));

        QueueProtocolListener queueProtocolListener = new QueueProtocolListener(clientAPI.getQueueHandler());
        clientAPI.getProtocolHandler().registerAdapter(AddPlayerGameQueuePacket.class, queueProtocolListener);
        clientAPI.getProtocolHandler().registerAdapter(AddPlayerUHCQueuePacket.class, queueProtocolListener);
        clientAPI.getProtocolHandler().registerAdapter(QueueCreatePacket.class, queueProtocolListener);
        clientAPI.getProtocolHandler().registerAdapter(RemovePlayerQueuePacket.class, queueProtocolListener);

    }
}
