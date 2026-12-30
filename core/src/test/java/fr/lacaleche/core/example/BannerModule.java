package fr.lacaleche.core.example;

import fr.lacaleche.core.module.Module;
import fr.lacaleche.core.module.ModuleScope;

/** Shows the name of the server. */
public final class BannerModule implements Module {

    private final Screen screen;
    private final String host;

    public BannerModule(Screen screen, String host) {
        this.screen = screen;
        this.host = host;
    }

    @Override
    public void start(ModuleScope scope) {
        scope.own(this.screen.showBanner(this.host));
    }
}
