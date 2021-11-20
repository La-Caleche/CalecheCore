package fr.lacaleche.core.events.interfaces;

import fr.lacaleche.core.events.CoreEvent;

public interface IListenerManager {

    /**
     * TODO
     *
     * @since 1.0.0
     * */
    public void registerListener(CoreListener listener);
    
    /**
     * TODO
     * */
    public void callEvent(CoreEvent event);
    
}
