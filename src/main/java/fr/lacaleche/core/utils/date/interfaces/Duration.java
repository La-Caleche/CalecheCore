package fr.lacaleche.core.utils.date.interfaces;

import java.time.LocalDateTime;
import java.util.Collection;

public interface Duration {

    Collection<IParser> parsers();

    LocalDateTime date();

    String rawInput();

    String dateToHumanReadable();

    String durationToHumanReadable();

}
