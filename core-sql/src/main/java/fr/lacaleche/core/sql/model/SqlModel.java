package fr.lacaleche.core.sql.model;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.sql.Database;
import fr.lacaleche.core.sql.model.annotation.BelongsTo;
import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.HasMany;
import fr.lacaleche.core.sql.model.annotation.HasOne;
import fr.lacaleche.core.sql.model.annotation.Id;
import fr.lacaleche.core.sql.model.annotation.NoCache;
import fr.lacaleche.core.sql.model.annotation.Property;
import org.joor.Reflect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Timer;

/**
 * A row of a table, as an object that saves itself. Its class names the table with
 * {@link Entity} and its columns with {@link Property} and {@link BelongsTo}.
 *
 * <p>One made with {@code new} is not in the database, and knows none, until {@link Database#insert} is given it. One
 * that is read is made without its constructor: its fields hold what its row has, and nothing else.
 */
public abstract class SqlModel {

    private static final Logger LOGGER = LoggerFactory.getLogger(SqlModel.class);
    private static final List<Class<? extends Annotation>> FOLLOWED = List.of(Property.class, BelongsTo.class, HasMany.class, HasOne.class);

    private Database database;
    private Timer expiry;
    /** What the table holds, field by field, as far as this model knows. */
    private Map<String, Object> cachedValues = new HashMap<>();
    private boolean waitBeforeSave;
    // Asked by any thread that saves, set by the one that reads.
    private volatile boolean halfRead;

    @Id
    private int id;

    @Property
    @NoCache
    private LocalDateTime createdAt;

    @Property
    @NoCache
    private LocalDateTime updatedAt;

    /** Called by the database for a model it is given, and for one it reads. */
    public final void attachTo(Database database) {
        this.database = database;
    }

    /**
     * Called by the database for a model it has read: the fields its row leaves empty are followed too, from what they
     * hold, so that {@link #save} sees them change. Core 2 forgot them in a model read twice, and lost the change.
     */
    public final void followEmptyFields() {
        Reflect reflect = Reflect.on(this);
        for (String field : this.followedFields())
            if (!this.cachedValues.containsKey(field)) this.cachedValues.put(field, reflect.get(field));
    }

    /**
     * Called by the database: true while it reads the model, and for good if it could not read it to its end. Writing it
     * would then empty the columns that were not read. A model that was never read, such as a new one, is not half read.
     */
    public final void setHalfRead(boolean halfRead) {
        this.halfRead = halfRead;
    }

    /**
     * Called by the database before it writes the model.
     *
     * @throws IllegalStateException if it is half read
     */
    public final void refuseHalfRead(String change) {
        if (this.halfRead)
            throw new IllegalStateException("The %s #%d is not %s: it could not be read whole, and what is missing would be written empty. The logs say why. It can be again after a refresh() that succeeds"
                    .formatted(this.getClass().getSimpleName(), this.id, change));
    }

    /**
     * Writes every column of the row, if at least one field changed since it was read. A {@link BelongsTo} that is null
     * is left out: its column keeps the id it has.
     *
     * @throws IllegalStateException if the model could not be read whole: nothing is written, until a {@link #refresh}
     *                               reads it
     */
    public void save() {
        if (this.waitBeforeSave) return;
        if (this.entity().updateLocked()) return;
        // Even if nothing seems to have changed: a reading that failed has lost what the row holds.
        this.refuseHalfRead("saved");

        Database database = this.database();
        this.warnOnMainThread("saved");
        if (this.updatedValues().isEmpty()) {
            LOGGER.atLevel(database.debug().detailLevel()).log("Nothing to update for {} #{}", this.getClass().getSimpleName(), this.id);
            return;
        }

        database.datastore().save(this);
        database.tell(new ModelChange(ModelChange.Kind.SAVED, this));
    }

    /** @param force ends what {@link #waitBeforeSave} started */
    public void save(boolean force) {
        if (force) this.waitBeforeSave = false;
        this.save();
    }

    /** From now on {@link #save()} does nothing, until {@link #save(boolean) save(true)}: several changes, one query. */
    public void waitBeforeSave() {
        this.waitBeforeSave = true;
    }

    /** @throws IllegalStateException if the model comes from a row that could not be read whole */
    public void insert() {
        Database database = this.database();
        this.warnOnMainThread("inserted");
        database.datastore().insert(this);
        database.tell(new ModelChange(ModelChange.Kind.INSERTED, this));
    }

    public void insertOrSave() {
        if (this.id == 0) this.insert();
        else this.save();
    }

    public void delete() {
        if (this.entity().deleteLocked()) return;

        Database database = this.database();
        this.warnOnMainThread("deleted");
        database.datastore().delete(this);
        database.cache().remove(this);
        database.tell(new ModelChange(ModelChange.Kind.DELETED, this));
    }

    /** Reads the row again, into this same object. */
    public void refresh() {
        this.database().datastore().refresh(this);
    }

    /** Keeps the model in the cache, unless one with its id already is there. */
    public void cache() {
        if (this.database().cache().add(this)) this.followFields();
    }

    /** @param time in milliseconds, after which the model leaves the cache if {@link #expire} allows it */
    public void expireIn(long time) {
        this.expiry = this.database().cache().expireIn(this, time);
    }

    public void expireNow() {
        this.database().cache().remove(this);
    }

    public void cancelExpiration() {
        this.database().cache().cancel(this.expiry);
    }

    /**
     * A question, asked when the model is about to leave the cache: may it? {@link #expireNow} is what makes it leave.
     *
     * @return false to stay
     */
    public boolean expire() {
        return true;
    }

    /** Called each time the model is read from its row, once its fields are there. One that is not whole can throw: it is not kept. */
    public void loaded() {
    }

    /**
     * Called after {@link #loaded}.
     *
     * @return false to be left out of what is read; the model stays in the cache
     */
    public boolean valid() {
        return true;
    }

    /**
     * Called once the update is written, before the listeners are told.
     *
     * <p>An override calls {@code super.saved()}. Without it, the change has no row in the table {@code logs}, and the
     * model still compares its fields with the values before the change: the next {@link #save} writes them again.
     */
    public void saved() {
        if (!this.entity().logLocked()) this.log("Update", this.updatedValuesText());

        this.refreshCachedValues();
        this.cache();
    }

    /**
     * Called once the row is written, before the listeners are told.
     *
     * <p>An override calls {@code super.inserted()}. Without it, the insert has no row in the table {@code logs}, and the
     * model is neither read back nor put in the cache: it has no dates, and {@link #save} sees no change to write.
     */
    public void inserted() {
        if (!this.entity().logLocked()) this.log("Insert", this.idText());

        this.refresh();
        this.cache();
    }

    /**
     * Called once the row is gone, before the listeners are told. An override calls {@code super.deleted()}, which writes
     * the row of the table {@code logs}.
     */
    public void deleted() {
        if (!this.entity().logLocked()) this.log("Delete", this.idText());
    }

    /** @return 0 until the model is inserted */
    public int getId() {
        return this.id;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return this.updatedAt;
    }

    /** The table. */
    public String getEntityName() {
        return this.entity().value();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        return other instanceof SqlModel model && this.id == model.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.getClass().getName());
    }

    /** @throws IllegalStateException if the model was given to none */
    protected final Database database() {
        if (this.database == null)
            throw new IllegalStateException("This %s belongs to no database yet: call database.insert(model) first".formatted(this.getClass().getSimpleName()));
        return this.database;
    }

    private Entity entity() {
        return ModelAnnotations.entity(this.getClass());
    }

    private void warnOnMainThread(String change) {
        if (this.database.isMainThread())
            LOGGER.warn("A {} is {} on the main thread, which waits for MySQL: do it off that thread", this.getClass().getSimpleName(), change);
    }

    private void log(String change, String data) {
        this.database().insert(new Log(change + " " + this.getClass().getSimpleName(), data));
    }

    private void followFields() {
        Reflect reflect = Reflect.on(this);
        for (String field : this.followedFields()) this.cachedValues.put(field, reflect.get(field));
    }

    private List<String> followedFields() {
        return FOLLOWED.stream()
                .flatMap(annotation -> ModelAnnotations.fields(this.getClass(), annotation).stream())
                .filter(field -> !field.isAnnotationPresent(NoCache.class))
                .map(Field::getName)
                .toList();
    }

    private void refreshCachedValues() {
        this.updatedValues().forEach((field, change) -> this.cachedValues.put(field, change.after()));
    }

    private Map<String, FieldChange> updatedValues() {
        Map<String, FieldChange> updated = new HashMap<>();
        Reflect reflect = Reflect.on(this);
        this.cachedValues.forEach((field, before) -> {
            if (field.equals("id")) return;
            Object after = reflect.get(field);
            if (!Objects.equals(after, before)) updated.put(field, new FieldChange(before, after));
        });
        return updated;
    }

    private String updatedValuesText() {
        ObjectNode text = this.idNode();
        this.updatedValues().forEach((field, change) -> text.set(field, JsonNodeFactory.instance.objectNode()
                .put("before", FieldChange.text(change.before()))
                .put("after", FieldChange.text(change.after()))));
        return text.toString();
    }

    private String idText() {
        return this.idNode().toString();
    }

    private ObjectNode idNode() {
        return JsonNodeFactory.instance.objectNode().put("id", this.id);
    }

    private record FieldChange(Object before, Object after) {

        private static String text(Object value) {
            if (value == null) return "NULL";
            return value instanceof byte[] bytes ? bytes.length + " bytes" : value.toString();
        }
    }
}
