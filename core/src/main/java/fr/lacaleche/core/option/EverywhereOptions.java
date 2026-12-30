package fr.lacaleche.core.option;

/** Opens every option for all the servers that share the store, whatever reach is asked for. */
record EverywhereOptions(Options options) implements Options {

    @Override
    public <T> Option<T> open(String name, T otherwise, OptionKind<T> kind, OptionReach reach) {
        return this.options.open(name, otherwise, kind, OptionReach.EVERY_SERVER);
    }
}
