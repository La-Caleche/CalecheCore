package fr.lacaleche.core.example;

import fr.lacaleche.core.event.CoreEventHandler;

public final class PlayerListener {

    private static final int TEN_SECONDS = 10 * 20;

    private final WelcomeModule module;

    public PlayerListener(WelcomeModule module) {
        this.module = module;
    }

    @CoreEventHandler
    void onJoin(PlayerJoined event) {
        this.module.say(event, "welcome.hello");
        if (this.module.helps()) this.module.tasks().main().later(TEN_SECONDS, () -> this.module.say(event, "welcome.help"));
    }
}
