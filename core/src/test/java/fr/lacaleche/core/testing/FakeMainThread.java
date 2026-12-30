package fr.lacaleche.core.testing;

import fr.lacaleche.core.task.MainThread;

/** The main thread of a test: it ticks when the test says so. */
public final class FakeMainThread implements MainThread {

    private Runnable work = () -> { };

    @Override
    public AutoCloseable onTick(Runnable newWork) {
        this.work = newWork;
        return () -> this.work = () -> { };
    }

    public void tick() {
        this.work.run();
    }

    public void tick(int times) {
        for (int count = 0; count < times; count++) this.tick();
    }
}
