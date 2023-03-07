package fr.lacaleche.core.databases.mysql.models.events;

import fr.lacaleche.core.events.CoreEvent;

public class ModelSavedEvent extends CoreEvent {

    private Object resource;

    public ModelSavedEvent(Object resource) {
        this.resource = resource;
    }

    public Object getResource() {
        return resource;
    }

}
