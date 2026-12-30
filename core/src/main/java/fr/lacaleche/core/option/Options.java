package fr.lacaleche.core.option;

/**
 * Opens options: values that staff change while the server runs, and that hold at its next start.
 * A name is unique on a server, whatever its case.
 */
public interface Options {

    /**
     * Opens an option with the value that was kept, or with this one while nobody changed it.
     *
     * @throws IllegalArgumentException when the name is already taken
     */
    <T> Option<T> open(String name, T otherwise, OptionKind<T> kind, OptionReach reach);

    default Option<Boolean> flag(String name, boolean otherwise) {
        return this.open(name, otherwise, OptionKind.flag(), OptionReach.ONE_SERVER);
    }

    default Option<Integer> number(String name, int otherwise) {
        return this.open(name, otherwise, OptionKind.number(), OptionReach.ONE_SERVER);
    }

    default Option<Long> number(String name, long otherwise) {
        return this.open(name, otherwise, OptionKind.longNumber(), OptionReach.ONE_SERVER);
    }

    default Option<String> text(String name, String otherwise) {
        return this.open(name, otherwise, OptionKind.text(), OptionReach.ONE_SERVER);
    }

    default <E extends Enum<E>> Option<E> choice(String name, E otherwise) {
        return this.open(name, otherwise, OptionKind.choice(otherwise.getDeclaringClass()), OptionReach.ONE_SERVER);
    }

    /** The same methods, for options that hold on every server that shares the store. */
    default Options everywhere() {
        return new EverywhereOptions(this);
    }
}
