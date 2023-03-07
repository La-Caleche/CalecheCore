package fr.lacaleche.core.databases.mysql.models.events;

import fr.lacaleche.core.events.CoreEvent;

public class ModelCreatedEvent extends CoreEvent {

    private Object resource;

    public ModelCreatedEvent(Object resource) {
        this.resource = resource;
    }

    public Object getResource() {
        return resource;
    }
    
}
