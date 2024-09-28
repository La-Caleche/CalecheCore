package fr.lacaleche.core.commands.interfaces;

import fr.lacaleche.core.models.clients.CoreClient;
import fr.lacaleche.core.models.i18n.LocaleCaptionProvider;
import fr.lacaleche.core.models.i18n.interfaces.Locale;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.utils.commons.pairs.Pair;
import org.incendo.cloud.Command;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.annotations.AnnotationParser;
import org.incendo.cloud.permission.Permission;
import org.incendo.cloud.permission.PermissionResult;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Interface for Command Manager.
 *
 * @author Malo ALLAIN
 * @since 1.0.0
 * */
public interface CoreCommandManager<C> {

    List<IModuleHandler> getHandlers();

    void registerHandler(IModuleHandler handler);

    /**
     * TODO
     * */
    void setCloudCommandManager(CommandManager<C> commandManager);

    /**
     * TODO
     * */
    void setCloudAnnotationParser(AnnotationParser<C> annotationParser);

    /**
     * TODO
     * */
    void setArgumentsCommandManager(ArgumentsCommandManager<C> argumentsCommandManager);

    /**
     * TODO
     * */
    CommandManager<C> getCloudCommandManager();

    /**
     * TODO
     * */
    AnnotationParser<C> getCloudAnnotationParser();

    /**
     * TODO
     * */
    LocaleCaptionProvider<C> getCaptionProvider();

    /**
     * TODO
     */
    ArgumentsCommandManager<C> getArgumentsCommandManager();

    /**
     * Function to define a new Minecraft Command.
     *
     * @since 1.0.0
     *
     * @param command object of the newly registred command
     * */
    void registerNewCommand(IModule module, CloudCommand command);

    /**
     * Function to unregister a valid Core Command.
     *
     * @since 1.0.0
     *
     * @param command class object of the command
     * @return true if command as been succesfully unregistered of false if error occured (Such as command didn't registered yet)
     * */
    boolean unregisterCommand(IModule module, Class<?> command);

    /**
     * TODO
     * */
    void unregisterModuleCommands(IModule module);

    /**
     * TODO
     * */
    Map<Class<?>, Pair<CloudCommand, Collection<Command<C>>>> getModuleCommands(IModule module);

    /**
     * TODO
     * */
    Pair<CloudCommand, Collection<Command<C>>> getCommandsFor(IModule module, Class<?> commandClazz);

    /**
     * TODO
     * */
    PermissionResult hasPermission(CoreClient coreClient, Permission permission);

    /**
     * TODO
     * */
    boolean allowed(CoreClient coreClient, String rootCommand);

    /**
     * TODO
     * */
    boolean isRegisteredFor(IModule module, Class<?> command);

    /**
     * TODO
     * */
    CoreClient getClient(C sender);

    /**
     * TODO
     */
    Locale locale(C sender);

}
