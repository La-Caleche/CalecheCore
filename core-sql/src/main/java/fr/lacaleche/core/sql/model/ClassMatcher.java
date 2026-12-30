package fr.lacaleche.core.sql.model;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Which class a platform uses in place of a shared one: a rank of Pipe is a {@code PaperRank} on Paper. A field that
 * {@link fr.lacaleche.core.sql.model.annotation.BelongsTo belongs to} the shared class is read as the platform's own;
 * whoever searches for one asks {@link #match} first.
 */
public final class ClassMatcher {

    private final Map<Class<?>, Class<?>> matches = new ConcurrentHashMap<>();

    /** For the entry class of a server: nothing takes a match back. */
    public <T> ClassMatcher registerMatch(Class<T> shared, Class<? extends T> own) {
        if (shared == null || own == null) throw new IllegalArgumentException("A match needs two classes: " + shared + ", " + own);

        Class<?> before = this.matches.putIfAbsent(shared, own);
        if (before != null) throw new IllegalArgumentException("%s is already replaced by %s".formatted(shared.getName(), before.getName()));
        return this;
    }

    /** @return the class itself when nothing replaces it */
    @SuppressWarnings("unchecked") // registerMatch only takes a class of the same kind.
    public <T> Class<? extends T> match(Class<T> shared) {
        if (shared == null) throw new IllegalArgumentException("No class to match");
        return (Class<? extends T>) this.matches.getOrDefault(shared, shared);
    }
}
