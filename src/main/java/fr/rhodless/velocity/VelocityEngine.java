package fr.rhodless.velocity;

import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.inject.Inject;
import com.hazelcast.map.IMap;
import com.velocitypowered.api.event.EventManager;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import fr.rhodless.shared.API;
import fr.rhodless.shared.ClientAPI;
import fr.rhodless.shared.mongo.MongoHandler;
import fr.rhodless.shared.profile.ClientProfile;
import fr.rhodless.shared.profile.ClientProfileHandler;
import fr.rhodless.velocity.listeners.GlobalListener;
import fr.rhodless.velocity.player.PlayerHandler;
import fr.rhodless.velocity.utils.concurrent.CombinedExecutor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentMap;
import java.util.logging.Logger;

@Getter
@Plugin(id = "velocityengine", name = "VelocityEngine", version = "1.0", authors = {"Rhodless"})
public class VelocityEngine {
    @Getter
    private static VelocityEngine instance;

    private final ClientAPI client;
    private final ProxyServer server;
    private final Logger logger;

    private final ListeningScheduledExecutorService executorService;
    private final PlayerHandler playerHandler;

    @Inject
    public VelocityEngine(ProxyServer server, Logger logger) {
        instance = this;

        this.client = new ClientAPI(logger);
        API.setImplementation(client);

        this.server = server;
        this.logger = logger;

        this.executorService = MoreExecutors.listeningDecorator(new CombinedExecutor("Bukkit-Engine"));
        this.playerHandler = new PlayerHandler(this);

        this.loadProfiles();
    }

    private void loadProfiles() {
        ClientAPI clientAPI = this.getClient();
        ClientProfileHandler profileHandler = clientAPI.getProfileHandler();
        MongoHandler mongoHandler = clientAPI.getMongoHandler();
        IMap<UUID, ClientProfile> playersCache = profileHandler.getPlayersCache();

        mongoHandler.getProfileCollection()
                .findAll(ClientProfile.class)
                .buffer(100) // Regroupe les profils par lots de 100
                .subscribe(profiles -> {
                    Map<UUID, ClientProfile> profileMap = new HashMap<>();
                    for (ClientProfile profile : profiles) {
                        profileMap.put(profile.getUniqueId(), profile);
                    }
                    playersCache.putAllAsync(profileMap);
                }, Throwable::printStackTrace, () -> System.out.println("Chargement des profils terminé"));
    }



    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        this.registerListeners();
    }

    private void registerListeners() {
        EventManager eventManager = this.server.getEventManager();

        eventManager.register(this, new GlobalListener(this));
    }
}
