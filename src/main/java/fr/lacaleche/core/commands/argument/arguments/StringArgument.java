package fr.lacaleche.core.commands.argument.arguments;

import fr.lacaleche.core.commands.argument.interfaces.Argument;
import fr.lacaleche.core.commands.argument.interfaces.ArgumentManager;
import fr.lacaleche.core.commands.argument.interfaces.Completer;

import java.util.Collections;
import java.util.List;

public class StringArgument extends DefaultArgument {

    public StringArgument(String key) {
        super(key);
    }

    @Override
    public void completer(Completer completer) {}

}
