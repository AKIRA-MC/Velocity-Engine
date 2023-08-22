package fr.rhodless.velocity.util.scheduler.list;

import fr.rhodless.velocity.util.scheduler.AbstractScheduler;
import fr.rhodless.velocity.util.scheduler.Scheduler;

public class TimeScheduler extends AbstractScheduler {
    private long ticks = 0;

    private final long time;
    private final Runnable onFinish;

    public TimeScheduler(long time) {
        this.time = time;
        this.onFinish = null;
    }

    public TimeScheduler(long time, Runnable onFinish) {
        this.time = time;
        this.onFinish = onFinish;
    }

    public long getTime() {
        return time;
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
