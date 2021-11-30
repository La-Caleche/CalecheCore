package fr.lacaleche.core.commands;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.commands.annotations.*;
import fr.lacaleche.core.commands.argument.ArgumentManagerImpl;
import fr.lacaleche.core.commands.argument.ArgumentsImpl;
import fr.lacaleche.core.commands.argument.arguments.StringArgument;
import fr.lacaleche.core.commands.argument.interfaces.Argument;
import fr.lacaleche.core.commands.argument.interfaces.ArgumentManager;
import fr.lacaleche.core.commands.argument.interfaces.Completer;
import fr.lacaleche.core.commands.enums.CommandResult;
import fr.lacaleche.core.commands.interfaces.Arguments;
import fr.lacaleche.core.commands.interfaces.CommandManager;
import fr.lacaleche.core.commands.utils.CommandsUtils;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import static fr.lacaleche.core.commands.utils.CommandsUtils.*;

public abstract class GlobalCommandManager implements CommandManager {

    private static Map<String, Class<CoreCommand>> commands = new HashMap<>();
    private static Map<String, Class<CoreCommand>> aliases = new HashMap<>();
    private static Map<String, Object> commandsCache = new HashMap<>();

    /**
     * {@inheritDoc}
     */
    @Override
    public CoreCommand registerNewCommand(Class<?> newCommand) {
        CoreCommand command = null;
        Class<CoreCommand> classCommand = (Class<CoreCommand>) newCommand;
        if ((command = validateCommand(classCommand)) == null)
            return null;

        if (!this.isRegistered(command.label())) {
            commands.put(command.label(), classCommand);
            for (String alias : command.aliases()) {
                if (!aliases.containsKey(alias)) aliases.put(alias, classCommand);
            }
        }
        return command;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean unregisterCommand(Class<?> unregistered) {
        CoreCommand command = null;
        Class<CoreCommand> classCommand = (Class<CoreCommand>) unregistered;
        if ((command = validateCommand(classCommand)) == null || !this.isRegistered(command.label()))
            return false;

        commands.remove(command.label());
        for (String alias : command.aliases()) {
            aliases.remove(alias);
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CoreCommandImpl handleCommand(Object sender, String label, String userInput, String[] arguments) {
        if (!isRegistered(label)) return null;

        Class<CoreCommand> object = getCommand(label);
        CoreCommand coreCommand = validateCommand(object);
        if (!coreCommand.enabled()) return null;
        return this.handleChild(label, sender, object, userInput, arguments);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CoreCommandImpl handleChild(String label, Object sender, Class<?> command, String userInput, String[] arguments) {
        if (arguments.length > 0) {
            for (Class<?> subCommands : command.getDeclaredClasses()) {
                CommandChild child = validateChild(subCommands);
                if (child != null && child.label().equalsIgnoreCase(arguments[0]) && child.enabled())
                    return this.handleChild(label, sender, subCommands, userInput, Arrays.copyOfRange(arguments, 1, arguments.length));
            }
        }
        ArgumentManager manager = this.parseArguments(command, arguments);
        CoreCommandImpl coreCommand = new CoreCommandImpl(label, sender, command, manager);
        coreCommand.setUserArguments(arguments);
        coreCommand.setUserInput(userInput);

        return coreCommand;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ArgumentManager handleArguments(Class<?> command) {
        ArgumentManager argumentManager = new ArgumentManagerImpl(command);

        Method method = CommandsUtils.validateArguments(command);
        Object instance = CalecheCore.get().getCommandManager().getCachedInstance(command);

        if (method != null && instance != null) invokeArgumentsManager(method, instance, argumentManager);
        argumentManager.addArgument(new StringArgument("default"));

        return argumentManager;
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public boolean validatePermissions(Object sender) {
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CommandResult executeCommand(Object sender, Class<?> command, ArgumentManager manager) {
        Object[] executors = validateExecutor(command);
        if (executors == null) return CommandResult.MISSING_EXECUTOR;
        CommandExecutor executor = (CommandExecutor) executors[0];
        Method method = (Method) executors[1];

        Object instance = this.getCachedInstance(command);
        if (instance == null) return CommandResult.COMMAND_NOT_FOUND;
        if (!this.validateSender(executor, sender)) return CommandResult.BAD_EXECUTOR;
        if (!this.validatePermissions(sender)) return CommandResult.MISSING_PERMISSION;

        if (!this.validateArguments(manager)) return CommandResult.MISSING_ARGUMENT;

        boolean result = invokeExecutor(method, sender, instance, new ArgumentsImpl(manager));

        if (!result) {
            CoreCommand coreCommand = validateCommand(command.getSuperclass());
            if (coreCommand != null) this.parseHelpToSender(command, sender);
        }

        return result ? CommandResult.COMMAND_SUCESS : CommandResult.COMMAND_FAILED;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isRegistered(String label) {
        return commands.containsKey(label) || aliases.containsKey(label);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Class<CoreCommand>> getCommands() {
        return commands;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Class<CoreCommand> getCommand(String label) {
        if (!this.isRegistered(label)) return null;
        Class<CoreCommand> object = commands.containsKey(label) ? commands.get(label) : aliases.get(label);
        return object;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void parseCompleter(Object sender, Completer completer) {
        ArgumentManager manager = completer.getArgumentManager();
        Argument currentArgument = manager.getArgument(completer.index() >= manager.getArguments().size() ? manager.getArguments().size() - 1 : completer.index());

        for (Class<?> method : manager.getCommand().getDeclaredClasses()) {
            if (method.isAnnotationPresent(CommandChild.class)) {
                CommandChild child = method.getAnnotation(CommandChild.class);
                if (child.label().startsWith(currentArgument.getValue().toLowerCase()))
                    completer.add(child.label());
            }
        }

        if (completer.next()) completer.incrementIndex();
        int argumentsSize = manager.getArguments().size() - 1;
        if (argumentsSize > 0 && completer.index() <= argumentsSize) {
            Argument argument = manager.getArgument(completer.index() - 1);
            argument.completer(completer);

            List<String> completed = new ArrayList<>();
            for (String parsed : completer.getCompleter()) {
                if (!completer.doValidation()) {
                    completed.add(parsed);
                    continue;
                }

                if (completer.next() || parsed.toLowerCase().startsWith(argument.getValue().toLowerCase()))
                    completed.add(parsed);
            }
            completer.setCompleter(completed);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void customCompleter(Completer completer) {
        Method method = validateCompleter(completer.getArgumentManager().getCommand());
        if (method == null) return;

        Object instance = CalecheCore.get().getCommandManager().getCachedInstance(completer.getArgumentManager().getCommand());
        if (instance == null) return;

        invokeCustomCompleter(method, instance, completer);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object getCachedInstance(Class<?> command) {
        Object instance = null;

        if (commandsCache.containsKey(command.getName())) instance = commandsCache.get(command.getName());
        else {
            try {
                commandsCache.put(command.getName(), instance = command.newInstance());
            } catch (InstantiationException | IllegalAccessException e) {
                SentryAPIImpl.getInstance().captureException(e);
            }
        }
        return instance;
    }

    @Override
    public boolean validateArguments(ArgumentManager argumentManager) {
        for (Argument argument : argumentManager.getArguments()) {
            String value = argument.getValue();
            if (argument.isMandatory() && value.isBlank()) return false;
        }
        return true;
    }

    /**
     * Parse simple arguments array to a map with related keys
     * defined in the command annotation header using the field
     * {@link CoreCommand} or {@link CommandChild}
     *
     * @return a map containing arguments values related to his keys defined in command annotation
     * @since 1.0.0
     */
    private ArgumentManager parseArguments(Class<?> command, String[] arguments) {
        ArgumentManager manager = this.handleArguments(command);
        String join = Arrays.stream(arguments).collect(Collectors.joining(" "));

        manager.getArgument("default").setValue(join);
        if (manager.getArguments().size() == 1) return manager;
        for (int index = 0; index < arguments.length; index++) {
            Argument argument;
            if (index < manager.getArguments().size() - 1) {
                argument = manager.getArgument(index);
                if (argument.getKey().equals("default")) continue;
                argument.setValue(arguments[index]);
            } else {
                argument = manager.getArgument(manager.getArguments().size() - 2);
                if (argument.isMultiple()) argument.setValue(argument.getValue().concat(" " + arguments[index]));
            }
        }
        return manager;
    }

}

