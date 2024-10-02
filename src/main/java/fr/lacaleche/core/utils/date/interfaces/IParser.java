package fr.lacaleche.core.utils.date.interfaces;

import fr.lacaleche.core.utils.date.Formats;

import java.time.LocalDateTime;

public interface IParser {
    Formats getFormat();

    LocalDateTime apply(LocalDateTime ldt, String value);

    boolean match(String value);
}
