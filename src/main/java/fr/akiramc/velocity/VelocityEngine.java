package fr.akiramc.velocity;

import com.google.common.util.concurrent.ListeningScheduledExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Dependency;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.velocity.command.CommandHandler;
import fr.akiramc.velocity.maintenance.MaintenanceHandler;
import fr.akiramc.velocity.player.PlayerHandler;
import fr.akiramc.velocity.queue.QueueHandler;
import fr.akiramc.velocity.queue.thread.QueueThread;
import fr.akiramc.velocity.scheduler.SchedulerHandler;
import fr.akiramc.velocity.server.ServerHandler;
import fr.akiramc.velocity.server.generation.GenerationHandler;
import fr.akiramc.velocity.server.staff.StaffHandler;
import fr.akiramc.velocity.server.updater.BroadcastThread;
import fr.akiramc.velocity.server.updater.MuteUpdaterThread;
import fr.akiramc.velocity.server.updater.NetworkUpdaterThread;
import fr.akiramc.velocity.util.concurrent.CombinedExecutor;
import lombok.Getter;

import java.net.InetAddress;
import java.util.logging.Logger;

@Getter
@Plugin(id = "velocityengine", name = "VelocityEngine", version = "1.0", authors = {"Rhodless"}, dependencies = {
        @Dependency(id = "dependency")
})
public class VelocityEngine {
    @Getter
    private static VelocityEngine instance;

    private final ProxyServer server;
    private final ClientAPI clientAPI;
    private final Logger logger;
    private ListeningScheduledExecutorService executorService;

    private SchedulerHandler schedulerHandler;
    private PlayerHandler playerHandler;
    private CommandHandler commandHandler;
    private MaintenanceHandler maintenanceHandler;
    private GenerationHandler generationHandler;
    private QueueHandler queueHandler;

    private StaffHandler staffHandler;
    private ServerHandler serverHandler;
    private QueueThread queueThread;

    @Inject
    public VelocityEngine(ProxyServer server, Logger logger) {
        instance = this;

        String velocityIP = server.getBoundAddress().getAddress().getHostAddress();
        API.setImplementation(this.clientAPI = new ClientAPI(velocityIP, server.getBoundAddress().getPort(), logger));

        this.server = server;
        this.logger = logger;
        this.executorService = MoreExecutors.listeningDecorator(new CombinedExecutor("Velocity-Engine"));
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        this.schedulerHandler = new SchedulerHandler(this);
        this.commandHandler = new CommandHandler(this);
        this.playerHandler = new PlayerHandler(this);
        this.staffHandler = new StaffHandler(this);
        this.maintenanceHandler = new MaintenanceHandler(this);
        this.generationHandler = new GenerationHandler(this);
        this.serverHandler = new ServerHandler(this);
        this.queueHandler = new QueueHandler(this);

        new NetworkUpdaterThread(this);
        new MuteUpdaterThread(this);
        new BroadcastThread(this);

        this.queueThread = new QueueThread(this);
    }
}
