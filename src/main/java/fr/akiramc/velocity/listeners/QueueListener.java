package fr.akiramc.velocity.listeners;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import fr.akiramc.shared.server.bukkit.queue.QueueHandler;
import fr.akiramc.shared.server.bukkit.queue.impl.UHCServerQueue;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.server.scheduler.Scheduler;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class QueueListener {
    private final QueueHandler queueHandler;

    @Subscribe
    public void onPlayerLogout(DisconnectEvent event) {
        UUID player = event.getPlayer().getUniqueId();

        if (queueHandler.getGameQueue(player) != null) {
            queueHandler.getGameQueue(player).removePlayer(player);
        }

        if (queueHandler.getUHCQueue(player) != null) {
            new Scheduler.Builder()
                    .asLaterTask(5 * 60 * 20L)
                    .asTask(() -> {
                        UHCServerQueue serverQueue = queueHandler.getUHCQueue(player);

                        if (serverQueue != null) {
                            serverQueue.removePlayer(player);
                        }
                    })
                    .addSupplierCanceller(() -> queueHandler.getUHCQueue(player) == null)
                    .addSupplierCanceller(() -> VelocityEngine.getInstance().getServer().getPlayer(player).isPresent())
                    .run();
        }
    }

}
