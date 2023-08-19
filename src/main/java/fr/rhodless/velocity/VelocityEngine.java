package fr.rhodless.velocity;

import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.inject.Inject;
import com.velocitypowered.api.event.EventManager;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Dependency;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import fr.rhodless.shared.API;
import fr.rhodless.shared.ClientAPI;
import fr.rhodless.shared.antivpn.ClientAntiVPNHandler;
import fr.rhodless.shared.guild.ClientGuild;
import fr.rhodless.shared.guild.ClientGuildHandler;
import fr.rhodless.shared.mongo.MongoHandler;
import fr.rhodless.shared.profile.ClientProfile;
import fr.rhodless.shared.profile.ClientProfileHandler;
import fr.rhodless.shared.punishment.ClientPunishment;
import fr.rhodless.shared.punishment.ClientPunishmentHandler;
import fr.rhodless.shared.server.protocol.queue.AddPlayerGameQueuePacket;
import fr.rhodless.shared.server.protocol.queue.AddPlayerUHCQueuePacket;
import fr.rhodless.shared.server.protocol.queue.QueueCreatePacket;
import fr.rhodless.shared.server.protocol.queue.RemovePlayerQueuePacket;
import fr.rhodless.velocity.command.impl.commands.queue.QueueCommands;
import fr.rhodless.velocity.listeners.QueueListener;
import fr.rhodless.velocity.queue.QueueProtocolListener;
import fr.rhodless.velocity.queue.QueueThread;
import fr.rhodless.shared.server.protocol.send.SendPlayerPacket;
import fr.rhodless.velocity.command.CommandHandler;
import fr.rhodless.velocity.command.impl.commands.link.LinkCommand;
import fr.rhodless.velocity.command.impl.commands.message.MessageCommands;
import fr.rhodless.velocity.command.impl.subcommands.*;
import fr.rhodless.velocity.command.impl.commands.punishment.PunishmentCommands;
import fr.rhodless.velocity.listeners.GlobalListener;
import fr.rhodless.velocity.listeners.PunishmentListener;
import fr.rhodless.velocity.player.PlayerHandler;
import fr.rhodless.velocity.protocol.send.SendPlayerListener;
import fr.rhodless.velocity.staff.StaffHandler;
import fr.rhodless.velocity.updater.MuteUpdaterThread;
import fr.rhodless.velocity.updater.NetworkUpdaterThread;
import fr.rhodless.velocity.util.concurrent.CombinedExecutor;
import fr.rhodless.velocity.util.scheduler.EngineSchedulerHandler;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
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

    private EngineSchedulerHandler schedulerHandler;
    private QueueThread queueThread;

    @Inject
    public VelocityEngine(ProxyServer server, Logger logger) {
        instance = this;

        API.setImplementation(this.clientAPI = new ClientAPI(logger));

        this.server = server;
        this.logger = logger;

        this.executorService = MoreExecutors.listeningDecorator(new CombinedExecutor("Bukkit-Engine"));
        this.playerHandler = new PlayerHandler(this);
        this.commandHandler = new CommandHandler(this);
        this.staffHandler = new StaffHandler(this);

        this.loadProfiles();
        this.loadGuilds();
        this.loadWhitelistedIPs();
        this.loadPunishments();
    }

    private void loadProfiles() {
        ClientAPI clientAPI = this.getClientAPI();
        ClientProfileHandler profileHandler = clientAPI.getProfileHandler();
        MongoHandler mongoHandler = clientAPI.getMongoHandler();

        mongoHandler.getProfileCollection().findAll(ClientProfile.class).subscribe(profile -> {
            String name = profile.getName();
            UUID uuid = profile.getUniqueId();
            long lastSeen = profile.getLastSeen();

            profileHandler.getNameToUUIDCache().putAsync(name.toLowerCase(), uuid);
            profileHandler.getUuidToNameCache().putAsync(uuid, name);
            if (profile.getDiscordId() != null) {
                profileHandler.getDiscordToUUIDCache().putAsync(profile.getDiscordId(), uuid);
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

        mongoHandler.getGuildCollection().findAll(ClientGuild.class).subscribe(clientGuild -> {
            guildHandler.getGuilds().put(clientGuild.getId(), clientGuild);
            guildHandler.getNameToId().put(clientGuild.getName().toLowerCase(), clientGuild.getId());
        });
    }

    private void loadWhitelistedIPs() {
        ClientAntiVPNHandler antiVPNHandler = clientAPI.getAntiVPNHandler();
        MongoHandler mongoHandler = clientAPI.getMongoHandler();

        mongoHandler.getWhitelistedIPsCollection().findAll().map(document -> document.get("_id")).subscribe(o -> {
            String id = (String) o;

            antiVPNHandler.getWhitelistedIps().add(id);
        });
    }

    private void loadPunishments() {
        ClientPunishmentHandler punishmentHandler = clientAPI.getPunishmentHandler();
        MongoHandler mongoHandler = clientAPI.getMongoHandler();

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

        new NetworkUpdaterThread(this);
        new MuteUpdaterThread(this);

        this.schedulerHandler = new EngineSchedulerHandler(this);
        this.queueThread = new QueueThread(clientAPI);
    }

    private void registerListeners() {
        EventManager eventManager = this.server.getEventManager();

        //server.getCommandManager().unregister("server");
        server.getCommandManager().unregister("velocity");
        server.getCommandManager().unregister("glist");
        server.getCommandManager().unregister("shutdown");

        eventManager.register(this, new GlobalListener(this));
        eventManager.register(this, new PunishmentListener(this));
        eventManager.register(this, new QueueListener(clientAPI.getQueueHandler()));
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

        commandHandler.registerCommands(new MessageCommands(this));
        commandHandler.registerCommands(new PunishmentCommands(this));
        commandHandler.registerCommands(new LinkCommand(this));
        commandHandler.registerCommands(new QueueCommands(this));
    }

    private void registerPackets() {
        clientAPI.getProtocolHandler().registerAdapter(SendPlayerPacket.class, new SendPlayerListener(this));
        QueueProtocolListener queueProtocolListener = new QueueProtocolListener(clientAPI.getQueueHandler());
        clientAPI.getProtocolHandler().registerAdapter(AddPlayerGameQueuePacket.class, queueProtocolListener);
        clientAPI.getProtocolHandler().registerAdapter(AddPlayerUHCQueuePacket.class, queueProtocolListener);
        clientAPI.getProtocolHandler().registerAdapter(QueueCreatePacket.class, queueProtocolListener);
        clientAPI.getProtocolHandler().registerAdapter(RemovePlayerQueuePacket.class, queueProtocolListener);
    }
}
