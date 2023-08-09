package fr.rhodless.velocity.listeners;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import fr.rhodless.shared.server.bukkit.queue.QueueHandler;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.util.scheduler.Scheduler;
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
                    .asTask(() -> queueHandler.getUHCQueue(player).removePlayer(player))
                    .addSupplierCanceller(() -> queueHandler.getUHCQueue(player) == null)
                    .addSupplierCanceller(() -> VelocityEngine.getInstance().getServer().getPlayer(player).isPresent())
                    .run();
        }
    }

}
