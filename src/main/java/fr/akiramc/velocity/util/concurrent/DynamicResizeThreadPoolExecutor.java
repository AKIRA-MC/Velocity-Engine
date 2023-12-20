package fr.akiramc.velocity.util.concurrent;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import fr.akiramc.shared.API;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class DynamicResizeThreadPoolExecutor extends ThreadPoolExecutor {

    private static final short MAX_THREAD_POOL_SIZE = 512;
    private static final short MIN_THREAD_POOL_SIZE = 4;

    private static final ExecutorService BURST_EXECUTOR = Executors.newCachedThreadPool(new ThreadFactoryBuilder()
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
                    API.getLogger().warning("Falling back to burst executor due to overload. Active threads: "
                            + getActiveCount() + ". Core threads: " + getCorePoolSize() + ". Queue Size: " + getQueue().size() + ".");
                    BURST_EXECUTOR.execute(command);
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
