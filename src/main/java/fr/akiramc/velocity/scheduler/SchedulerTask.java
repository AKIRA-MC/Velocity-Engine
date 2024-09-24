package fr.akiramc.velocity.scheduler;

import java.util.concurrent.TimeUnit;

public class SchedulerTask implements Runnable {
    private final SchedulerHandler schedulerHandler;

    public SchedulerTask(SchedulerHandler schedulerHandler) {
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
