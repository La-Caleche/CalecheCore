package fr.lacaleche.core.redis.example;

import fr.lacaleche.core.module.Module;
import fr.lacaleche.core.module.ModuleScope;
import fr.lacaleche.core.redis.Redis;
import fr.lacaleche.core.task.Tasks;

import java.util.HashMap;
import java.util.Map;

/** Knows the place of each warp, the same on every server. */
public final class WarpsModule implements Module {

    private final Redis redis;
    private final String everyServer;
    private final Map<String, WarpPlace> places = new HashMap<>();
    private Tasks tasks;

    public WarpsModule(Redis redis, String everyServer) {
        this.redis = redis;
        this.everyServer = everyServer;
    }

    @Override
    public void start(ModuleScope scope) {
        this.tasks = scope.tasks();
        scope.own(this.redis.add(new WarpListener(this)));
    }

    /** Every server hears it, this one too: the place changes there and here in the same way. */
    public void move(String warp, WarpPlace place) {
        this.redis.publish(this.everyServer, new WarpMoved(warp, place));
    }

    Tasks tasks() {
        return this.tasks;
    }

    void put(String warp, WarpPlace place) {
        this.places.put(warp, place);
    }

    /** @return null when no warp has this name */
    WarpPlace find(String warp) {
        return this.places.get(warp);
    }
}
