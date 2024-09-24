package fr.akiramc.velocity.scheduler;

import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.scheduler.list.SupplierScheduler;
import fr.akiramc.velocity.scheduler.list.TimeScheduler;
import lombok.Getter;
import org.apache.commons.lang3.Validate;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@Getter
public class Scheduler {
    private final VelocityEngine velocityEngine;

    private final Runnable runnable;
    private final List<AbstractScheduler> schedulers;
    private final SchedulerType schedulerType;

    private final long period;
    private final long time;

    private long ticks;

    public Scheduler(VelocityEngine velocityEngine, Runnable runnable, List<AbstractScheduler> schedulers, SchedulerType schedulerType, long period, long time) {
        this.velocityEngine = velocityEngine;
        this.runnable = runnable;
        this.schedulers = schedulers;
        this.schedulerType = schedulerType;
        this.period = period;
        this.time = time;
    }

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

    public void cancel() {
        velocityEngine.getServer().getScheduler().buildTask(velocityEngine, () -> velocityEngine.getSchedulerHandler().getSchedulers().remove(this)).schedule();
    }

    private void runRunnable() {
        try {
            this.runnable.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static class Builder {
        private final List<AbstractScheduler> schedulers = new ArrayList<>();
        private SchedulerType type;
        private Runnable runnable;
        private long period = 0;
        private long time = 0;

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

        public Scheduler run() {
            Validate.notNull(type, "Type cannot be null");

            if (this.runnable == null) {
                this.runnable = () -> {
                };
            }

            return switch (type) {
                case TIMER ->
                        VelocityEngine.getInstance().getSchedulerHandler().runTaskTimer(runnable, period, time, schedulers.toArray(new AbstractScheduler[0]));
                case LATER -> VelocityEngine.getInstance().getSchedulerHandler().runTaskLater(runnable, time);
            };
        }
    }
}
