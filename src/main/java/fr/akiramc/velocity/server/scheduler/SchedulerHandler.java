package fr.akiramc.velocity.server.scheduler;

public interface SchedulerHandler {
    Scheduler runTaskTimer(Runnable runnable, long period, long time, AbstractScheduler... schedulers);

    Scheduler runTaskTimer(Runnable runnable, long time, AbstractScheduler... schedulers);

    Scheduler runTaskLater(Runnable runnable, long time);
}
