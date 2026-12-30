package fr.lacaleche.core.example;

/** What the example needs from the game. */
public interface Screen {

    void say(String player, String text);

    /** Shows a text at the top of everyone's screen, until it is closed. */
    AutoCloseable showBanner(String text);

}
