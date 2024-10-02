package fr.lacaleche.core.events.interfaces;

import fr.lacaleche.core.events.CoreEvent;
import fr.lacaleche.core.modules.interfaces.IModule;

public interface IListenerManager {

    /**
     * TODO
     *
     * @since 1.0.0
     * */
    void registerCustomListener(IModule module, CoreListener listener);

    /**
     * TODO
     *
     * @since 1.0.0
     * */
    void unregisterCustomListener(CoreListener listener);

    /**
     * TODO
     *
     * @since 1.0.0
     * */
    void unregisterCustomListeners(IModule module);
    
    /**
     * TODO
     * */
    void callEvent(CoreEvent event);
    
}
