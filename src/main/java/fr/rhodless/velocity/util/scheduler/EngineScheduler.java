package fr.rhodless.velocity.util.scheduler;

import fr.rhodless.velocity.VelocityEngine;

import java.util.List;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class EngineScheduler implements Scheduler {
    private final Runnable runnable;
    private final List<AbstractScheduler> schedulers;
    private final SchedulerType schedulerType;

    private final long period;
    private final long time;

    private long ticks;

    public EngineScheduler(Runnable runnable, List<AbstractScheduler> schedulers, SchedulerType schedulerType, long period, long time) {
        this.runnable = runnable;
        this.schedulers = schedulers;
        this.schedulerType = schedulerType;
        this.period = period;
        this.time = time;
    }

    @Override
    public void run() {
        boolean shouldStop = false;
        for (AbstractScheduler scheduler : this.schedulers) {
            if (!scheduler.onTick(this)) {
                shouldStop = true;
                break;
            }
        }

        if (shouldStop) {
            this.cancel();
            return;
        }

        if (this.schedulerType == SchedulerType.LATER && this.ticks == this.time) {
            this.runRunnable();
            this.cancel();
            return;
        }

        if (this.schedulerType == SchedulerType.TIMER && this.ticks >= this.period
                && (this.ticks - this.period) % this.time == 0) {
            this.runRunnable();
        }

        this.ticks++;
    }

    @Override
    public void cancel() {
        VelocityEngine.getInstance().getServer().getScheduler().buildTask(VelocityEngine.getInstance(), () -> {
            VelocityEngine.getInstance().getSchedulerHandler().getSchedulers().remove(this);
        }).schedule();
    }

    @Override
    public long getTicks() {
        return ticks;
    }

    private void runRunnable() {
        try {
            this.runnable.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
