package fr.lacaleche.core.commands.argument.arguments;

import fr.lacaleche.core.commands.argument.interfaces.ArgumentManager;
import fr.lacaleche.core.commands.argument.interfaces.Completer;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class IntegerArgument extends DefaultArgument {

    public IntegerArgument(String key) {
        super(key);
    }

    @Override
    public void completer(Completer completer) {
        completer.addAll(IntStream.rangeClosed(0, 10).boxed().map(integer -> integer.toString()).collect(Collectors.toList()));
    }
}
