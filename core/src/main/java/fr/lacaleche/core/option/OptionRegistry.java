package fr.lacaleche.core.option;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** The options of a server. Its entry class makes one, over the store that keeps them. */
public final class OptionRegistry implements Options {

    private static final String SERVER = "";

    private final OptionStore store;
    private final Map<String, Option<?>> options = new LinkedHashMap<>();

    public OptionRegistry(OptionStore store) {
        this.store = store;
    }

    @Override
    public <T> Option<T> open(String name, T otherwise, OptionKind<T> kind, OptionReach reach) {
        return this.open(SERVER, name, otherwise, kind, reach);
    }

    /** The same options, for one owner: closing them closes the ones it opened, and frees their names. */
    public OwnedOptions ownedBy(String owner) {
        return new OwnedOptions(this, owner);
    }

    /** Every option that is open, in the order they were opened. */
    public synchronized List<Option<?>> all() {
        return List.copyOf(this.options.values());
    }

    /** The open option of this name, whatever its case. */
    public synchronized Optional<Option<?>> find(String name) {
        return Optional.ofNullable(this.options.get(key(name)));
    }

    synchronized <T> Option<T> open(String owner, String name, T otherwise, OptionKind<T> kind, OptionReach reach) {
        Option<?> taken = this.options.get(key(name));
        if (taken != null)
            throw new IllegalArgumentException("The option %s is already open%s: give this one another name"
                    .formatted(taken.name(), taken.owner().isEmpty() ? "" : ", by " + taken.owner()));

        Option<T> option = new Option<>(name, owner, otherwise, kind, reach, this.store);
        this.options.put(key(name), option);
        return option;
    }

    synchronized void close(Option<?> option) {
        this.options.remove(key(option.name()));
        option.close();
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
