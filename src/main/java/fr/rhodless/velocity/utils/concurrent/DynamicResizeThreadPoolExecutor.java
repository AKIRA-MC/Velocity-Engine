package fr.rhodless.velocity.utils.concurrent;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import fr.rhodless.bukkit.BukkitEngine;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/*
 * This file is part of Akira.
 *
 * Copyright © 2019, Rhodless <contact@rhodless.fr>. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class DynamicResizeThreadPoolExecutor extends ThreadPoolExecutor {

    private static final short MAX_THREAD_POOL_SIZE = 512;
    private static final short MIN_THREAD_POOL_SIZE = 4;

    private static final ExecutorService burstExecutor = Executors.newCachedThreadPool(new ThreadFactoryBuilder()
            .setNameFormat(" Burst Thread #%1$d").build());

    private final AtomicLong lastCheck = new AtomicLong(0L);

    DynamicResizeThreadPoolExecutor(String executorName) {
        super(MIN_THREAD_POOL_SIZE, MAX_THREAD_POOL_SIZE, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(),
                new ThreadFactoryBuilder().setNameFormat(executorName + " Pool Thread #%1$d").build());
    }

    @Override
    public void execute(@NotNull Runnable command) {
        long current = System.currentTimeMillis();
        if (current - lastCheck.get() > TimeUnit.SECONDS.toMillis(2L)) {
            if (getActiveCount() >= getCorePoolSize()) {
                if (getCorePoolSize() < MAX_THREAD_POOL_SIZE) {
                    setCorePoolSize(getCorePoolSize() + MIN_THREAD_POOL_SIZE);
                } else if (getQueue().size() > 25) {
                    BukkitEngine.getInstance().getLogger().warning("Falling back to burst executor due to overload. Active threads: "
                            + getActiveCount() + ". Core threads: " + getCorePoolSize() + ". Queue Size: " + getQueue().size() + ".");
                    burstExecutor.execute(command);
                    return;
                }
            } else if (getActiveCount() <= getCorePoolSize() - MIN_THREAD_POOL_SIZE && getCorePoolSize() > MIN_THREAD_POOL_SIZE) {
                setCorePoolSize(getCorePoolSize() - MIN_THREAD_POOL_SIZE);
            }

            lastCheck.set(current);
        }

        super.execute(command);
    }
}
