package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.SqlModel;

import java.util.function.Consumer;

/** Writes down the calls Morph makes on a model, in their order. */
public abstract class TracedModel extends SqlModel {

    /** Static: Morph makes the models it reads without calling a constructor. */
    private static Consumer<String> trace = line -> { };

    public static void traceTo(Consumer<String> trace) {
        TracedModel.trace = trace;
    }

    @Override
    public void loaded() {
        this.tell("loaded");
        super.loaded();
    }

    @Override
    public boolean valid() {
        this.tell("valid");
        return super.valid();
    }

    @Override
    public void cache() {
        this.tell("cache");
        super.cache();
    }

    @Override
    public void saved() {
        this.tell("saved");
        super.saved();
    }

    @Override
    public void inserted() {
        this.tell("inserted");
        super.inserted();
    }

    @Override
    public void deleted() {
        this.tell("deleted");
        super.deleted();
    }

    @Override
    public boolean expire() {
        this.tell("expire");
        return super.expire();
    }

    private void tell(String call) {
        trace.accept("%s %s #%d".formatted(call, this.getClass().getSimpleName(), this.getId()));
    }
}
