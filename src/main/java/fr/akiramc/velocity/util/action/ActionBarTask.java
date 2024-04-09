package fr.akiramc.velocity.util.action;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.velocity.VelocityEngine;
import net.kyori.adventure.text.Component;

import java.util.concurrent.TimeUnit;

public class ActionBarTask implements Runnable {

    private final VelocityEngine velocityEngine;
    private final ActionBarHandler actionBarHandler;

    public ActionBarTask(VelocityEngine velocityEngine, ActionBarHandler actionBarHandler) {
        this.velocityEngine = velocityEngine;
        this.actionBarHandler = actionBarHandler;

        velocityEngine.getServer().getScheduler()
                .buildTask(velocityEngine, this)
                .repeat(50L, TimeUnit.MILLISECONDS)
                .schedule();
    }

    @Override
    public void run() {
        for (Player player : velocityEngine.getServer().getAllPlayers()) {
            Component finalRender = actionBarHandler.getFinalRender(player);
            if (finalRender != null) {
                player.sendActionBar(finalRender);
            }
        }
    }
}
