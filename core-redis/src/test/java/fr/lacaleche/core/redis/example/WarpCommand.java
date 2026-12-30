package fr.lacaleche.core.redis.example;

import fr.lacaleche.core.redis.Redis;
import fr.lacaleche.core.task.Tasks;

import java.util.function.Consumer;

/** Says where a warp of another server is. */
public final class WarpCommand {

    private final Redis redis;
    private final Tasks tasks;

    public WarpCommand(Redis redis, Tasks tasks) {
        this.redis = redis;
        this.tasks = tasks;
    }

    public void find(String server, String warp, Consumer<String> player) {
        this.redis.request(server, new WhereIsWarp(warp)).thenAccept(answer -> this.tasks.main().run(() ->
                player.accept(answer.isAccepted() ? warp + " is in " + answer.value().world() : answer.reason())));
    }
}
