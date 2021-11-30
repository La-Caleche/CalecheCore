package fr.lacaleche.core.commands.argument.arguments;

import fr.lacaleche.core.commands.argument.interfaces.ArgumentManager;
import fr.lacaleche.core.commands.argument.interfaces.Completer;

import java.util.Arrays;
import java.util.List;

public class BooleanArgument extends DefaultArgument {

    public BooleanArgument(String key) {
        super(key);
    }

    @Override
    public void completer(Completer completer) {
        completer.addAll(Arrays.asList("true", "false"));
    }
}
