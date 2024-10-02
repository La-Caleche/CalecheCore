package fr.lacaleche.core.databases.mysql.models.events;

import fr.lacaleche.core.events.CoreEvent;

public class ModelSavedEvent extends CoreEvent {

    private final Object resource;

    public ModelSavedEvent(Object resource) {
        super();
        this.resource = resource;
    }

    public Object getResource() {
        return resource;
    }

}
