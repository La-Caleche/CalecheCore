package fr.lacaleche.core.commands.interfaces;

import fr.lacaleche.core.commands.CoreCommandImpl;
import fr.lacaleche.core.commands.annotations.CommandExecutor;
import fr.lacaleche.core.commands.annotations.CoreCommand;
import fr.lacaleche.core.commands.argument.interfaces.ArgumentManager;
import fr.lacaleche.core.commands.argument.interfaces.Completer;
import fr.lacaleche.core.commands.enums.CommandResult;

import java.util.Map;

/**
 * Interface for Command Manager.
 *
 * @author Malo ALLAIN
 * @since 1.0.0
 * */
public interface CommandManager {

    /**
     * Function to define a new Aldostra Command.
     *
     * @since 1.0.0
     *
     * @param newCommand class object of the newly registred command
     * @return new registered Command
     * */
    public CoreCommand registerNewCommand(Class<?> newCommand);

    /**
     * Function to unregister a valid Core Command.
     *
     * @since 1.0.0
     *
     * @param command class object of the command
     * @return true if command as been succesfully unregistered of false if error occured (Such as command didn't registered yet)
     * */
    public boolean unregisterCommand(Class<?> command);

    /**
     * TODO
     * */
    public boolean validateSender(CommandExecutor executor, Object sender);

    /**
     * TODO
     * */
    public boolean validatePermissions(Object sender);

    /**
     * TODO
     * */
    public void parseHelpToSender(Class<?> command, Object object);

    /**
     * Function that handle Aldostra Command
     * Triggered when the player execute the command
     *
     * @since 1.0.0
     *
     * @param sender the command sender, can be a CommandSender or a Player
     *               if the command is a BukkitCommand.
     *               ProxiedPlayer if it's a BungeeCommand.
     * @param arguments array of all arguments used for the command
     *
     * @return executeCommand result.
     * */
    public CoreCommandImpl handleCommand(Object sender, String label, String userInput, String[] arguments);

    /**
     * Function that handle Aldostra Command
     * Triggered when the player execute the command
     *
     * @since 1.0.0
     *
     * @param sender the command sender, can be a CommandSender or a Player
     *               if the command is a BukkitCommand.
     *               ProxiedPlayer if it's a BungeeCommand.
     * @param classComand class object of the parent command
     * @param arguments array of all arguments used for the command
     *
     * @return last command occurence.
     * */
    public CoreCommandImpl handleChild(String label, Object sender, Class<?> classComand, String userInput, String[] arguments);

    /**
     * TODO
     * */
    public ArgumentManager handleArguments(Class<?> command);

    /**
     * Function that execute the command.
     *
     * @since 1.0.0
     *
     * @param sender the command sender, can be a CommandSender or a Player
     *               if the command is a BukkitCommand.
     *               ProxiedPlayer if it's a BungeeCommand.
     * @param command class object of the currently executed command
     * @param manager argument manager
     *
     * @return true if the command exist even if it's failed. If the command didn't exist, return false.
     * */
    CommandResult executeCommand(Object sender, Class<?> command, ArgumentManager manager);

    /**
     * Check if command is already registred as CoreCommand.
     *
     * @since 1.0.0
     *
     * @param label used to check if command is registred.
     *
     * @return true or false depend if command is registred
     * */
    public boolean isRegistered(String label);

    /**
     * Get all commands registred for Aldostra.
     *
     * @since 1.0.0
     *
     * @return Map that contains all registred CoreCommand
     * */
    public Map<String, Class<CoreCommand>> getCommands();

    /**
     * Search a command in the map using it's command label
     *
     * @since 1.0.0
     *
     * @param label command label that will be used to search the
     *              specified command.
     *
     * @return return CoreCommand linked to label if exist
     * */
    public Class<CoreCommand> getCommand(String label);

    /**
     * Search for cached Fake Command instance from class command
     * or create and cache it if not exist
     *
     * @since 1.0.0
     *
     * @param command the specified command to search
     *
     * @return instance of fake command for the specified command
     * */
    public Object getCachedInstance(Class<?> command);

    /**
     * TODO
     * */
    public void parseCompleter(Object sender, Completer completer);

    /**
     * TODO
     * */
    public void customCompleter(Completer completer);

    /**
     * TODO
     * */
    public boolean validateArguments(ArgumentManager manager);

}