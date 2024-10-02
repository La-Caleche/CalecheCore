package fr.lacaleche.core.tasks.events;

import fr.lacaleche.core.events.CoreEvent;

public class TickEvent extends CoreEvent {

    private final int tick;

    public TickEvent(int tick) {
        super();
        this.tick = tick;
    }

    public int getTick() {
        return this.tick;
    }

}
