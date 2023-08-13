package fr.rhodless.velocity.util.scheduler;

import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.util.scheduler.list.SupplierScheduler;
import fr.rhodless.velocity.util.scheduler.list.TimeScheduler;
import org.apache.commons.lang3.Validate;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public interface Scheduler {
    void run();

    void cancel();

    long getTicks();

    class Builder {
        private SchedulerType type;

        private Runnable runnable;
        private long period = 0;
        private long time = 0;

        private final List<AbstractScheduler> schedulers = new ArrayList<>();

        public Builder asTimerTask(long period, long time) {
            this.type = SchedulerType.TIMER;
            this.period = period;
            this.time = time;

            return this;
        }

        public Builder asTimerTask(long time) {
            return asTimerTask(0, time);
        }

        public Builder asLaterTask(long time) {
            this.type = SchedulerType.LATER;
            this.time = time;

            return this;
        }

        public Builder asTask(Runnable runnable) {
            this.runnable = runnable;

            return this;
        }

        public Builder addTimerCanceller(long time, Runnable runnable) {
            this.schedulers.add(new TimeScheduler(time, runnable));

            return this;
        }

        public Builder addTimerCanceller(long time) {
            this.schedulers.add(new TimeScheduler(time));

            return this;
        }

        public Builder addSupplierCanceller(Supplier<Boolean> supplier, Runnable runnable) {
            this.schedulers.add(new SupplierScheduler(supplier, runnable));

            return this;
        }

        public Builder addSupplierCanceller(Supplier<Boolean> supplier) {
            this.schedulers.add(new SupplierScheduler(supplier));

            return this;
        }

        public Builder withTimerPeriod(long period) {
            this.period = period;

            return this;
        }

        public Scheduler run() {
            Validate.notNull(type, "Type cannot be null");

            if (this.runnable == null) {
                this.runnable = () -> {
                };
            }

            return switch (type) {
                case TIMER -> VelocityEngine.getInstance().getSchedulerHandler().runTaskTimer(runnable, period, time, schedulers.toArray(new AbstractScheduler[0]));
                case LATER -> VelocityEngine.getInstance().getSchedulerHandler().runTaskLater(runnable, time);
            };
        }
    }
}
