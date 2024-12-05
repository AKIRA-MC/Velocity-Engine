package fr.akiramc.velocity.queue.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import fr.akiramc.shared.server.bukkit.queue.QueueHandler;
import fr.akiramc.shared.server.bukkit.queue.impl.HostServerQueue;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.scheduler.Scheduler;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class QueueListener {
    private final VelocityEngine velocityEngine;
    private final QueueHandler queueHandler;

    @Subscribe
    public void onPlayerLogout(DisconnectEvent event) {
        UUID player = event.getPlayer().getUniqueId();

        if (queueHandler.getGameQueue(player) != null) {
            queueHandler.getGameQueue(player).removePlayer(player);
        }

        if (queueHandler.getHostQueue(player) != null) {
            new Scheduler.Builder().asLaterTask(5 * 60 * 20L).addSupplierCanceller(() -> queueHandler.getHostQueue(player) == null).asTask(() -> {
                HostServerQueue serverQueue = queueHandler.getHostQueue(player);

                if (serverQueue != null) {
                    serverQueue.removePlayer(player);
                }
            }).addSupplierCanceller(() -> velocityEngine.getServer().getPlayer(player).isPresent()).run();
        }
    }

}
