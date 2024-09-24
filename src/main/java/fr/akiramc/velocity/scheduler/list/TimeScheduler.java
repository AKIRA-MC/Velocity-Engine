package fr.akiramc.velocity.scheduler.list;

import fr.akiramc.velocity.scheduler.AbstractScheduler;
import fr.akiramc.velocity.scheduler.Scheduler;
import lombok.Getter;

@Getter
public class TimeScheduler extends AbstractScheduler {
    private final long time;
    private final Runnable onFinish;
    private long ticks = 0;

    public TimeScheduler(long time) {
        this.time = time;
        this.onFinish = null;
    }

    public TimeScheduler(long time, Runnable onFinish) {
        this.time = time;
        this.onFinish = onFinish;
    }

    @Override
    public boolean onTick(Scheduler scheduler) {
        if (ticks++ == time) {
            if (this.onFinish != null) {
                this.onFinish.run();
            }
            return false;
        }

        return true;
    }
}
