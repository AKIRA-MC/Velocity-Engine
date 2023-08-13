package fr.rhodless.velocity.util.scheduler;

import java.util.concurrent.TimeUnit;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class SchedulerTask implements Runnable {
    private final EngineSchedulerHandler schedulerHandler;

    public SchedulerTask(EngineSchedulerHandler schedulerHandler) {
        this.schedulerHandler = schedulerHandler;

        schedulerHandler.getVelocityEngine().getServer().getScheduler()
                .buildTask(schedulerHandler.getVelocityEngine(), this)
                .repeat(50L, TimeUnit.MILLISECONDS)
                .schedule();
    }

    @Override
    public void run() {
        for (Scheduler scheduler : schedulerHandler.getSchedulers()) {
            try {
                scheduler.run();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
