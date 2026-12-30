package fr.lacaleche.core.example;

import fr.lacaleche.core.message.Messages;
import fr.lacaleche.core.module.Module;
import fr.lacaleche.core.module.ModuleScope;
import fr.lacaleche.core.option.Option;
import fr.lacaleche.core.task.Tasks;

import java.util.Map;

/** Greets the players who join, and helps them a little later. */
public final class WelcomeModule implements Module {

    private final Screen screen;
    private final Messages messages;
    private Option<Boolean> helps;
    private Tasks tasks;

    public WelcomeModule(Screen screen, Messages messages) {
        this.screen = screen;
        this.messages = messages;
    }

    @Override
    public void start(ModuleScope scope) {
        this.helps = scope.options().flag("WELCOME_HELP", true);
        this.tasks = scope.tasks();
        scope.events().add(new PlayerListener(this));
    }

    boolean helps() {
        return this.helps.value();
    }

    Tasks tasks() {
        return this.tasks;
    }

    void say(PlayerJoined joined, String key) {
        this.screen.say(joined.name(), this.messages.text(joined.locale(), key, Map.of("player", joined.name())));
    }
}
