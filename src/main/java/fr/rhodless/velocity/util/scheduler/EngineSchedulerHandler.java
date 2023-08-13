package fr.rhodless.velocity.util.scheduler;

import com.google.common.collect.Sets;
import fr.rhodless.velocity.VelocityEngine;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Set;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
public class EngineSchedulerHandler implements SchedulerHandler {
    private final VelocityEngine velocityEngine;

    private final SchedulerTask schedulerTask;
    private final Set<Scheduler> schedulers = Sets.newConcurrentHashSet();

    public EngineSchedulerHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;
        this.schedulerTask = new SchedulerTask(this);
    }

    @Override
    public Scheduler runTaskTimer(Runnable runnable, long period, long time, AbstractScheduler... schedulers) {
        Scheduler scheduler = new EngineScheduler(runnable, Arrays.asList(schedulers), SchedulerType.TIMER, period, time);

        this.schedulers.add(scheduler);

        return scheduler;
    }

    @Override
    public Scheduler runTaskTimer(Runnable runnable, long time, AbstractScheduler... schedulers) {
        return this.runTaskTimer(runnable, 0, time, schedulers);
    }

    @Override
    public Scheduler runTaskLater(Runnable runnable, long time) {
        Scheduler scheduler = new EngineScheduler(runnable, new ArrayList<>(), SchedulerType.LATER, 0, time);

        this.schedulers.add(scheduler);

        return scheduler;
    }
}
