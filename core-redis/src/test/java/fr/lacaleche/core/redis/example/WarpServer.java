package fr.lacaleche.core.redis.example;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.event.EventBus;
import fr.lacaleche.core.module.Modules;
import fr.lacaleche.core.option.OptionRegistry;
import fr.lacaleche.core.redis.Redis;
import fr.lacaleche.core.settings.CalecheSettings;
import fr.lacaleche.core.task.TaskRunner;

/** Only compiled: it would look for a Redis. */
public final class WarpServer implements AutoCloseable {

    private final Redis redis;
    private final TaskRunner tasks;
    private final Modules modules;

    public WarpServer(CalecheSettings settings, DebugMode debug, TaskRunner tasks, OptionRegistry options) {
        this.redis = Redis.connect(settings.redis(), settings.appName(), settings.host(), debug);
        this.tasks = tasks;
        this.modules = new Modules(new EventBus(), tasks, options);
        this.modules.add("warps", new WarpsModule(this.redis, settings.redis().mainChannel()));
        this.modules.startAll();
    }

    @Override
    public void close() {
        this.modules.stopAll();
        this.redis.close();
        this.tasks.close();
    }
}
