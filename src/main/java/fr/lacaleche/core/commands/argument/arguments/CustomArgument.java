package fr.lacaleche.core.commands.argument.arguments;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.commands.argument.interfaces.ArgumentManager;
import fr.lacaleche.core.commands.argument.interfaces.Completer;

import java.util.Arrays;
import java.util.List;

public class CustomArgument extends DefaultArgument {

    public CustomArgument(String key) {
        super(key);
    }

    @Override
    public void completer(Completer completer) {
        CalecheCore.get().getCommandManager().customCompleter(completer);
    }
}
