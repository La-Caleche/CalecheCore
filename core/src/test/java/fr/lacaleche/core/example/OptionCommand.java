package fr.lacaleche.core.example;

import fr.lacaleche.core.option.Option;
import fr.lacaleche.core.option.OptionRegistry;

/** What the command {@code /option <name> <value>} answers. */
public final class OptionCommand {

    private final OptionRegistry options;

    public OptionCommand(OptionRegistry options) {
        this.options = options;
    }

    public String change(String name, String typed) {
        Option<?> option = this.options.find(name).orElse(null);
        if (option == null) return "No option is named " + name;

        try {
            option.setText(typed);
            return option.name() + " is now " + option.text();
        } catch (IllegalArgumentException refused) {
            return refused.getMessage();
        }
    }
}
