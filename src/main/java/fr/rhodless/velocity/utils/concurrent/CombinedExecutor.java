package fr.rhodless.velocity.utils.concurrent;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.*;

/*
 * This file is part of Akira.
 *
 * Copyright © 2019, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class CombinedExecutor implements ExecutorService, ScheduledExecutorService {

    private final ScheduledExecutorService scheduledExecutorService;
    private final ExecutorService staticExecutorService;

    public CombinedExecutor(String executorName) {
        scheduledExecutorService = new ScheduledThreadPoolExecutor(4, new ThreadFactoryBuilder()
                .setNameFormat(executorName + " Scheduled Pool Thread #%1$d").build());
        staticExecutorService = new DynamicResizeThreadPoolExecutor(executorName);
    }

    @NotNull
    @Override
    public ScheduledFuture<?> schedule(@NotNull Runnable command, long delay, @NotNull TimeUnit unit) {
        return scheduledExecutorService.schedule(command, delay, unit);
    }

    @NotNull
    @Override
    public <V> ScheduledFuture<V> schedule(@NotNull Callable<V> callable, long delay, @NotNull TimeUnit unit) {
        return scheduledExecutorService.schedule(callable, delay, unit);
    }

    @NotNull
    @Override
    public ScheduledFuture<?> scheduleAtFixedRate(@NotNull Runnable command, long initialDelay, long period, @NotNull TimeUnit unit) {
        return scheduledExecutorService.scheduleAtFixedRate(command, initialDelay, period, unit);
    }

    @NotNull
    @Override
    public ScheduledFuture<?> scheduleWithFixedDelay(@NotNull Runnable command, long initialDelay, long delay, @NotNull TimeUnit unit) {
        return scheduledExecutorService.scheduleWithFixedDelay(command, initialDelay, delay, unit);
    }

    @Override
    public void shutdown() {
        scheduledExecutorService.shutdown();
        staticExecutorService.shutdown();
    }

    @NotNull
    @Override
    public List<Runnable> shutdownNow() {
        List<Runnable> running = new ArrayList<>();
        running.addAll(scheduledExecutorService.shutdownNow());
        running.addAll(staticExecutorService.shutdownNow());
        return running;
    }

    @Override
    public boolean isShutdown() {
        return scheduledExecutorService.isShutdown() && staticExecutorService.isShutdown();
    }

    @Override
    public boolean isTerminated() {
        return scheduledExecutorService.isTerminated() && staticExecutorService.isTerminated();
    }

    @Override
    public boolean awaitTermination(long timeout, @NotNull TimeUnit unit) throws InterruptedException {
        if (!scheduledExecutorService.isTerminated()) {
            return scheduledExecutorService.awaitTermination(timeout, unit);
        }
        return staticExecutorService.awaitTermination(timeout, unit);
    }

    @NotNull
    @Override
    public <T> Future<T> submit(@NotNull Callable<T> task) {
        return staticExecutorService.submit(task);
    }

    @NotNull
    @Override
    public <T> Future<T> submit(@NotNull Runnable task, T result) {
        return staticExecutorService.submit(task, result);
    }

    @NotNull
    @Override
    public Future<?> submit(@NotNull Runnable task) {
        return staticExecutorService.submit(task);
    }

    @NotNull
    @Override
    public <T> List<Future<T>> invokeAll(@NotNull Collection<? extends Callable<T>> tasks) throws InterruptedException {
        return staticExecutorService.invokeAll(tasks);
    }

    @NotNull
    @Override
    public <T> List<Future<T>> invokeAll(@NotNull Collection<? extends Callable<T>> tasks, long timeout, @NotNull TimeUnit unit)
            throws InterruptedException {
        return staticExecutorService.invokeAll(tasks, timeout, unit);
    }

    @NotNull
    @Override
    public <T> T invokeAny(@NotNull Collection<? extends Callable<T>> tasks) throws InterruptedException, ExecutionException {
        return staticExecutorService.invokeAny(tasks);
    }

    @Override
    public <T> T invokeAny(@NotNull Collection<? extends Callable<T>> tasks, long timeout, @NotNull TimeUnit unit)
            throws InterruptedException, ExecutionException, TimeoutException {
        return staticExecutorService.invokeAny(tasks, timeout, unit);
    }

    @Override
    public void execute(@NotNull Runnable command) {
        staticExecutorService.execute(command);
    }
}
