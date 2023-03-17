package fr.lacaleche.core.events;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.events.interfaces.IListenerManager;

public abstract class CoreEvent {
    private String name;
    private final boolean async;

    public CoreEvent() {
        this(false);
    }

    public CoreEvent(boolean isAsync) {
        this.async = isAsync;
    }

    public String getEventName() {
        if (this.name == null) {
            this.name = this.getClass().getSimpleName();
        }

        return this.name;
    }

    public final boolean isAsynchronous() {
        return this.async;
    }

    public void call() {
        synchronized (this) {
            IListenerManager manager = CalecheCore.get().getListenerManager();
            if (manager == null) return;

            manager.callEvent(this);
        }
    }

    public enum Result {
        DENY,
        DEFAULT,
        ALLOW;

        private Result() {
        }
    }
}
