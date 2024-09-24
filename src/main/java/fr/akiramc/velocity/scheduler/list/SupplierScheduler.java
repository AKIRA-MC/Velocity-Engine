package fr.akiramc.velocity.scheduler.list;

import fr.akiramc.velocity.scheduler.AbstractScheduler;
import fr.akiramc.velocity.scheduler.Scheduler;
import lombok.Getter;

import java.util.function.Supplier;

@Getter
public class SupplierScheduler extends AbstractScheduler {
    private final Supplier<Boolean> canceler;
    private final Runnable onFinish;

    public SupplierScheduler(Supplier<Boolean> canceler) {
        this.canceler = canceler;
        this.onFinish = null;
    }

    public SupplierScheduler(Supplier<Boolean> canceler, Runnable onFinish) {
        this.canceler = canceler;
        this.onFinish = onFinish;
    }

    @Override
    public boolean onTick(Scheduler scheduler) {
        if (this.canceler.get()) {
            if (this.onFinish != null) {
                this.onFinish.run();
            }
            return false;
        }

        return true;
    }
}
