package fr.lacaleche.core.databases.mysql.models.events;

import fr.lacaleche.core.events.CoreEvent;

public class ModelCreatedEvent extends CoreEvent {

    private final Object resource;

    public ModelCreatedEvent(Object resource) {
        super();
        this.resource = resource;
    }

    public Object getResource() {
        return resource;
    }
    
}
