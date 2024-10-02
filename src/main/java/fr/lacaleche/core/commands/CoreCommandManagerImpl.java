package fr.lacaleche.core.commands;

import com.google.common.base.Splitter;
import fr.lacaleche.core.Core;
import fr.lacaleche.core.commands.annotations.DisabledOnly;
import fr.lacaleche.core.commands.annotations.Locked;
import fr.lacaleche.core.commands.annotations.Permissions;
import fr.lacaleche.core.commands.annotations.mappers.DisabledOnlyAnnotationMapper;
import fr.lacaleche.core.commands.annotations.mappers.LockedAnnotationMapper;
import fr.lacaleche.core.commands.interfaces.ArgumentsCommandManager;
import fr.lacaleche.core.commands.interfaces.CloudCommand;
import fr.lacaleche.core.commands.interfaces.CoreCommandManager;
import fr.lacaleche.core.commands.parsers.*;
import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.models.clients.CoreClient;
import fr.lacaleche.core.models.clients.ranks.PermissionImpl;
import fr.lacaleche.core.models.i18n.LocaleCaptionProvider;
import fr.lacaleche.core.models.i18n.interfaces.Locale;
import fr.lacaleche.core.modules.ModuleClass;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.utils.commons.pairs.Pair;
import io.leangen.geantyref.TypeToken;
import org.incendo.cloud.CloudCapability;
import org.incendo.cloud.Command;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.annotations.AnnotationParser;
import org.incendo.cloud.permission.Permission;
import org.incendo.cloud.permission.PermissionResult;
import org.incendo.cloud.setting.ManagerSetting;

import java.util.*;

public abstract class CoreCommandManagerImpl<C> implements CoreCommandManager<C> {

    private CommandManager<C> cloudCommandManager;
    private AnnotationParser<C> cloudAnnotationParser;
    private LocaleCaptionProvider<C> captionProvider;
    private ArgumentsCommandManager<C> argumentsCommandManager;

    private final List<IModuleHandler> handlers;
    private final Map<IModule, Map<Class<?>, Pair<CloudCommand, Collection<Command<C>>>>> moduleCommands;

    public CoreCommandManagerImpl() {
        this.handlers = new ArrayList<>();
        this.moduleCommands = new HashMap<>();
    }

    @Override
    public List<IModuleHandler> getHandlers() {
        return handlers;
    }

    @Override
    public void registerHandler(IModuleHandler handler) {
        if (!this.handlers.contains(handler)) this.handlers.add(handler);
    }

    @Override
    public void setCloudCommandManager(CommandManager<C> commandManager) {
        this.cloudCommandManager = commandManager;
        this.cloudCommandManager.settings().set(ManagerSetting.ALLOW_UNSAFE_REGISTRATION, true);

        this.cloudCommandManager.parserRegistry()
                .registerAnnotationMapper(Locked.class, new LockedAnnotationMapper());

        this.cloudCommandManager.parserRegistry()
                .registerAnnotationMapper(DisabledOnly.class, new DisabledOnlyAnnotationMapper());

        this.cloudCommandManager.parserRegistry()
                .registerNamedParser("client", ClientParser.clientParser())
                .registerNamedParser("cached_client", CachedClientParser.clientParser())
                .registerParser(DurationDateParser.parser())
                .registerParser(FeatureParser.parser())
                .registerParser(FeatureValueParser.parser())
                .registerParser(LocaleParser.parser())
                .registerParser(RankParser.parser());

        this.cloudCommandManager.parserRegistry()
                .registerParserSupplier(TypeToken.get(IModule.class), options -> {
                    final boolean moduleLocked = options.get(CoreParameters.MODULE_LOCKED, false);
                    final boolean featureLocked = options.get(CoreParameters.FEATURE_LOCKED, false);
                    return new EnabledModuleParser<>(moduleLocked, featureLocked);
                });

        this.cloudCommandManager.parserRegistry()
                .registerParserSupplier(TypeToken.get(ModuleClass.class), options -> {
                    final boolean moduleLocked = options.get(CoreParameters.MODULE_LOCKED, false);
                    final boolean disabledOnly = options.get(CoreParameters.DISABLED_ONLY, false);
                    return new AvailableModulesParser<>(moduleLocked, disabledOnly);
                });

        this.captionProvider = new LocaleCaptionProvider<>();
        this.cloudCommandManager.captionRegistry().registerProvider(this.captionProvider);
    }

    @Override
    public void setCloudAnnotationParser(AnnotationParser<C> annotationParser) {
        this.cloudAnnotationParser = annotationParser;
        this.cloudAnnotationParser.registerBuilderModifier(
                Permissions.class,
                (permissions, builder) -> {
                    final String stringPermissions = String.join(",", permissions.permissions());
                    final String formattedPermission = String.format("lc_perms:perms=%s;strictPermLevel=%d;minPermLevel=%d", stringPermissions, permissions.strictPermLevel(), permissions.minPermLevel());
                    return builder.permission(Permission.of(formattedPermission));
                }
        );
    }

    @Override
    public void setArgumentsCommandManager(ArgumentsCommandManager<C> argumentsCommandManager) {
        this.argumentsCommandManager = argumentsCommandManager;
    }

    @Override
    public CommandManager<C> getCloudCommandManager() {
        return this.cloudCommandManager;
    }

    @Override
    public AnnotationParser<C> getCloudAnnotationParser() {
        return this.cloudAnnotationParser;
    }

    @Override
    public LocaleCaptionProvider<C> getCaptionProvider() {
        return captionProvider;
    }

    @Override
    public ArgumentsCommandManager<C> getArgumentsCommandManager() {
        return argumentsCommandManager;
    }

    @Override
    public void registerNewCommand(IModule module, CloudCommand command) {
        this.requireNonNull();

        final Class<?> commandClass = command.getClass();
        final Map<Class<?>, Pair<CloudCommand, Collection<Command<C>>>> commands = this.moduleCommands.getOrDefault(module, new HashMap<>());

        if (!isRegisteredFor(module, commandClass)) {
            commands.put(commandClass, Pair.of(command, this.getCloudAnnotationParser().parse(command)));
            this.moduleCommands.put(module, commands);
        }
    }

    @Override
    public boolean unregisterCommand(IModule module, Class<?> command) {
        this.requireNonNull();
        if (!this.getCloudCommandManager().hasCapability(CloudCapability.StandardCapabilities.ROOT_COMMAND_DELETION)) return true;

        if (!isRegisteredFor(module, command)) return false;
        final Map<Class<?>, Pair<CloudCommand, Collection<Command<C>>>> commands = this.getModuleCommands(module);
        final Pair<CloudCommand, Collection<Command<C>>> commandPair = commands.get(command);

        commandPair.getRight().forEach(cCommand -> this.cloudCommandManager.deleteRootCommand(cCommand.rootComponent().name()));

        commands.remove(command);
        this.moduleCommands.put(module, commands);

        return true;
    }

    @Override
    public void unregisterModuleCommands(IModule module) {
        final Map<Class<?>, Pair<CloudCommand, Collection<Command<C>>>> commands = this.getModuleCommands(module);
        if (commands == null || commands.isEmpty()) return;

        final Set<Class<?>> commandClasses = Set.copyOf(commands.keySet());
        commandClasses.forEach(clazz -> this.unregisterCommand(module, clazz));
    }

    @Override
    public Map<Class<?>, Pair<CloudCommand, Collection<Command<C>>>> getModuleCommands(IModule module) {
        return this.moduleCommands.get(module);
    }

    @Override
    public boolean isRegisteredFor(IModule module, Class<?> commandClazz) {
        final Map<Class<?>, Pair<CloudCommand, Collection<Command<C>>>> commands = this.moduleCommands.get(module);
        if (commands == null || commands.isEmpty()) return false;

        return commands.keySet().stream().anyMatch(clazz -> clazz.equals(commandClazz));
    }

    @Override
    public Pair<CloudCommand, Collection<Command<C>>> getCommandsFor(IModule module, Class<?> commandClazz) {
        final Map<Class<?>, Pair<CloudCommand, Collection<Command<C>>>> commands = this.moduleCommands.get(module);
        if (commands == null || commands.isEmpty()) return null;
        return commands.get(commandClazz);
    }

    @Override
    public boolean allowed(CoreClient coreClient, String rootCommand) {
        if (coreClient.isStaff()) return true;

        return this.getCloudCommandManager().rootCommands().stream().anyMatch(s -> {
            if (s.contains(":")) {
                final List<String> split = Splitter.on(':').splitToList(s);
                return split.get(1).equalsIgnoreCase(rootCommand);
            }
            return s.equalsIgnoreCase(rootCommand);
        });
    }

    @Override
    public PermissionResult hasPermission(CoreClient coreClient, Permission cloudPermission) {
        if (coreClient == null) return PermissionResult.allowed(cloudPermission);
        final Map<String, String> permissionsMap = Arrays.stream(cloudPermission.permissionString().substring(9).split(";")).map(s -> s.split("=")).collect(
                java.util.stream.Collectors.toMap(strings -> strings[0], strings -> strings.length > 1 ? strings[1] : ""));
        if (coreClient.isAdmin()) return PermissionResult.allowed(cloudPermission);

        final int minPermLevel = getInt(permissionsMap.get("minPermLevel"));
        final int strictPermLevel = getInt(permissionsMap.get("strictPermLevel"));
        final List<String> permissions = Splitter.on(',').splitToList(permissionsMap.get("perms"));

        if (minPermLevel == 0 && strictPermLevel == 0 && permissions.isEmpty())
            return PermissionResult.allowed(cloudPermission);

        boolean allowed = false;
        if (minPermLevel > 0 && coreClient.getRank().getPermissionLevel() >= minPermLevel)
            allowed = true;
        else if (strictPermLevel > 0 && coreClient.getRank().getPermissionLevel() == strictPermLevel)
            allowed = true;

        for (final String permName : permissions) {
            final fr.lacaleche.core.models.clients.ranks.interfaces.Permission permission = new ModelFilter<PermissionImpl>().model(PermissionImpl.class)
                    .cache(perm -> perm.getSlug().equalsIgnoreCase(permName))
                    .sql(sql -> sql.where("slug", permName)).saveInCache()
                    .def(() -> {
                        final PermissionImpl newPermission = new PermissionImpl(permName);
                        newPermission.save();
                        return newPermission;
                    })
                    .getOne();
            if (coreClient.hasPermission(permission)) allowed = true;
        }

        return PermissionResult.of(allowed, cloudPermission);
    }

    @Override
    public Locale locale(C sender) {
        return Core.get().getLocale(sender);
    }

    private int getInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void requireNonNull() {
        Objects.requireNonNull(this.cloudCommandManager, "Cloud Command Manager is not set");
        Objects.requireNonNull(this.cloudAnnotationParser, "Cloud Annotation Parser is not set");
    }

}

