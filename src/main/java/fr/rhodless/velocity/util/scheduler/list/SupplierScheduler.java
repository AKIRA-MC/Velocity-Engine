package fr.rhodless.velocity.util.scheduler.list;

import fr.rhodless.velocity.util.scheduler.AbstractScheduler;
import fr.rhodless.velocity.util.scheduler.Scheduler;

import java.util.function.Supplier;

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

    public Supplier<Boolean> getCanceler() {
        return canceler;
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
