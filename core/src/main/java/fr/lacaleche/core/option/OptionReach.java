package fr.lacaleche.core.option;

/** Which servers an option holds for. */
public enum OptionReach {

    /** Each server has its own value. */
    ONE_SERVER,
    /** The servers that share a store share the value. */
    EVERY_SERVER
}
