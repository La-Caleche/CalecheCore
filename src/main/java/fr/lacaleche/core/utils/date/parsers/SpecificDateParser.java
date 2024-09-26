package fr.lacaleche.core.utils.date.parsers;

import fr.lacaleche.core.utils.date.Formats;
import fr.lacaleche.core.utils.date.interfaces.IParser;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.logger.Source;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class SpecificDateParser implements IParser {

    @Override
    public Formats getFormat() {
        return Formats.DATE;
    }

    @Override
    public LocalDateTime apply(LocalDateTime ldt, String value) {
        try {
            DateTimeFormatter format = DateTimeFormatter.ofPattern(getFormat().getCompleter());
            return LocalDateTime.parse(value, format);
        } catch (DateTimeParseException ignored) {
            Logger.debugDev(Source.at("SpecificDateParser"), "Failed to parse date: %s", value);
        }
        return null;
    }

    @Override
    public boolean match(String value) {
        LocalDateTime date = apply(null, value);
        return date != null;
    }

}

