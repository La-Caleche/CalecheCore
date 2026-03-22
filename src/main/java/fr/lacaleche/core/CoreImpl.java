package fr.lacaleche.core;

import fr.lacaleche.core.commands.interfaces.CoreCommandManager;
import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.generic.ModelManagerImpl;
import fr.lacaleche.core.databases.generic.interfaces.Database;
import fr.lacaleche.core.databases.generic.interfaces.ModelManager;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.parser.ClassMatcherImpl;
import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.ClassMatcher;
import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.models.clients.AbstractCoreClient;
import fr.lacaleche.core.models.clients.CoreClient;
import fr.lacaleche.core.models.i18n.LocaleImpl;
import fr.lacaleche.core.models.i18n.builder.TranslationBuilder;
import fr.lacaleche.core.models.i18n.interfaces.Locale;
import fr.lacaleche.core.modules.CentralModuleManager;
import fr.lacaleche.core.modules.interfaces.ICentralModuleManager;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.tasks.interfaces.TaskManager;
import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.colors.AsciiColors;
import fr.lacaleche.core.utils.logger.Source;
import fr.lacaleche.core.utils.redis.JedisFactory;
import fr.lacaleche.core.utils.redis.packet.PacketManager;
import fr.lacaleche.core.utils.redis.packet.transaction.interfaces.ITransactionManager;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.settings.CoreSettings;
import fr.lacaleche.core.utils.settings.CoreSettingsImpl;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.joor.Reflect;
import org.joor.ReflectException;

import java.io.File;
import java.util.*;
import java.util.function.Function;

public class CoreImpl implements Core {

    private final CoreSettings coreSettings;

    private final SentryAPI sentryAPI;
    private Database database;
    private boolean disabling = false;

    private IListenerManager listenerManager;
    private ITransactionManager transactionManager;
    private JedisFactory factory;
    private final ModelManager modelManager;
    private final ICentralModuleManager centralModuleManager;

    private CoreCommandManager<?> commandManager;
    private Runnable shutdownHook;
    private TaskManager taskManager;

    private Locale<? extends TranslationBuilder<?>> defaultLocale;

    private final Map<Object, Function<Object, UUID>> recipientParsers = new HashMap<>();
    private final Map<Object, CoreClient<?, ?>> recipientsCache = new HashMap<>();
    private final ClassMatcher classMatcher;

    private final Thread mainThread;

    private final List<Object> childs;

    public CoreImpl() {
        this.coreSettings = new CoreSettingsImpl();

        this.sentryAPI = new SentryAPIImpl();
        this.modelManager = new ModelManagerImpl();
        this.centralModuleManager = new CentralModuleManager();
        this.classMatcher = new ClassMatcherImpl();

        this.childs = new ArrayList<>();

        this.mainThread = Thread.currentThread();
    }

    @Override
    public ModelManager getModelManager() {
        return modelManager;
    }

    @Override
    public Logger getLogger(String color, String child) {
        return LogManager.getLogger(color + StringUtils.capitalize(child) + AsciiColors.RESET);
    }

    @Override
    public <T> T getDatabase() {
        return (T) this.database;
    }

    @Override
    public void setDatabase(Database dbManager) {
        this.database = dbManager;
    }

    @Override
    public void registerJedisFactory(JedisFactory factory) {
        this.factory = factory;
    }

    @Override
    public JedisFactory getJedisFactory() {
        return factory;
    }

    @Override
    public PacketManager getPacketManager() {
        if (this.getJedisFactory() == null) return null;
        return this.getJedisFactory().getPacketManager();
    }

    @Override
    public Logger getLogger(String color) {
        String source = Source.searchClass().get();
        if (Boolean.parseBoolean(this.conf().confValues().get("logPackage"))) {
            source = Source.searchFullPackage().get();
            return this.getLogger(color, source.length() >= 40 ? CalecheDebug.shortPackage(source) : source);
        }

        return this.getLogger(color, source);
    }

    @Override
    public CoreCommandManager<?> getCommandManager() {
        return commandManager;
    }

    /**
     * Get the client from a generic recipient
     * <p>
     * Exception ignored because the sender is not a player
     * and we don't want to crash the server or show any error message
     *
     * @param recipient the recipient
     * @param <C>       the type of the recipient
     * @return the client
     */
    @Override
    public <C> @Nullable CoreClient<?, ?> getClient(C recipient) {
        CoreClient<?, ?> coreClient = this.recipientsCache.getOrDefault(recipient, null);
        if (coreClient != null) return coreClient;

        Function<C, UUID> parser = (Function<C, UUID>) this.recipientParsers.get(recipient.getClass());
        if (parser == null) {
            final Reflect reflect = Reflect.on(recipient);
            try {
                final UUID uuid = reflect.call("getUniqueId").get();
                if (uuid != null) {
                    coreClient = this.getClient(uuid);
                    if (coreClient != null) {
                        this.recipientsCache.put(recipient, coreClient);
                        return coreClient;
                    }
                }
            } catch (ReflectException ignored) {
            }

            return null;
        }

        final UUID uuid = parser.apply(recipient);
        if (uuid == null) return null;

        coreClient = this.getClient(uuid);
        if (coreClient != null) this.recipientsCache.put(recipient, coreClient);

        return coreClient;
    }

    @Override
    public @Nullable CoreClient<?, ?> getClient(UUID uuid) {
        return new ModelFilter<AbstractCoreClient>().model((Class<AbstractCoreClient>) Core.matchClass(CoreClient.class)).cache((client) -> client.getUUID().equals(uuid)).disableSql().getOne();
    }

    @Override
    public @Nullable CoreClient<?, ?> getClientById(int id) {
        return new ModelFilter<AbstractCoreClient>().model((Class<AbstractCoreClient>) Core.matchClass(CoreClient.class)).cache((client) -> client.getId() == id).disableSql().getOne();
    }

    @Override
    public @Nullable CoreClient<?, ?> instanciateClient(UUID uuid, String username) {
        try {
            return (CoreClient<?, ?>) Core.matchClass(CoreClient.class).getConstructor(UUID.class, String.class).newInstance(uuid, username);
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    @Override
    public ClassMatcher getClassMatcher() {
        return classMatcher;
    }

    @Override
    public void setShutdownHook(Runnable shutdownHook) {
        this.shutdownHook = shutdownHook;
    }

    @Override
    public Runnable getShutdownHook() {
        return shutdownHook;
    }

    @Override
    public TaskManager getTaskManager() {
        return taskManager;
    }

    @Override
    public void setTaskManager(TaskManager taskManager) {
        this.taskManager = taskManager;
    }

    @Override
    public <C> void setCommandManager(CoreCommandManager<C> commandManager) {
        this.commandManager = commandManager;
    }

    @Override
    public <C> void registerRecipientParser(Class<C> clazz, Function<C, UUID> parser) {
        this.recipientParsers.put(clazz, (Function<Object, UUID>) parser);
    }

    @Override
    public Locale<? extends TranslationBuilder<?>> getDefaultLocale() {
        if (this.defaultLocale == null)
            this.defaultLocale = new ModelFilter<LocaleImpl>().model(LocaleImpl.class).sql(sql -> sql.where(new Where("is_default", true))).cache(LocaleImpl::isDefault).getOne();
        return this.defaultLocale;
    }

    @Override
    public <C> @NonNull Locale<? extends TranslationBuilder<?>> getLocale(C recipient) {
        final CoreClient<?, ?> coreClient = this.getClient(recipient);
        return coreClient == null ? this.getDefaultLocale() : coreClient.getLocale();
    }

    @Override
    public void shutdown() {
        this.shutdown("Shutdown hook manually called. Please check what's happening.");
    }

    @Override
    public void shutdown(String reason) {
        if (shutdownHook != null) {
            fr.lacaleche.core.utils.logger.Logger.error(reason);
            shutdownHook.run();
        }
    }

    @Override
    public SentryAPI getSentry() {
        return this.sentryAPI;
    }

    @Override
    public <T extends IListenerManager> T getListenerManager() {
        return (T) listenerManager;
    }

    @Override
    public void setListenerManager(IListenerManager listenerManager) {
        this.listenerManager = listenerManager;
    }

    @Override
    public ITransactionManager getTransactionManager() {
        return this.transactionManager;
    }

    @Override
    public void setTransactionManager(ITransactionManager manager) {
        this.transactionManager = manager;
    }

    @Override
    public ICentralModuleManager getCentralModuleManager() {
        return this.centralModuleManager;
    }

    @Override
    public void registerChild(Object child) {
        this.childs.add(child);
    }

    @Override
    public List<Object> getChilds() {
        return childs;
    }

    @Override
    public boolean isDisabling() {
        return disabling;
    }

    @Override
    public void setDisabling(boolean disabling) {
        this.disabling = disabling;
    }

    @Override
    public boolean isMainThread() {
        return Thread.currentThread().equals(this.mainThread);
    }

    @Override
    public CoreSettings conf() {
        return this.coreSettings;
    }

    @Override
    public File getDirectory(String path) {
        final File directory = new File(path);
        if (!directory.exists()) directory.mkdirs();
        return directory;
    }

    @Override
    public File getFile(File directory, String path) {
        final File tmp = new File(directory.getAbsolutePath(), path);
        final File parentFolder = this.getDirectory(tmp.getParent());
        return new File(parentFolder, tmp.getName());
    }

    @Override
    public File getFile(String path) {
        final File tmp = new File(path);
        final File parentFolder = this.getDirectory(tmp.getParent());
        return new File(parentFolder, tmp.getName());
    }

    @Override
    public File overwriteDirectory(String path) {
        final File directory = new File(path);
        try {
            if (directory.exists()) FileUtils.deleteDirectory(directory);
            directory.mkdirs();
        } catch (Exception exception) {
            SentryAPIImpl.getInstance().captureException(exception);
        }
        return directory;
    }

    public static Core getCore() {
        return CoreSingletonHelper.INSTANCE;
    }

    private static class CoreSingletonHelper {
        private static final Core INSTANCE = new CoreImpl();
    }

}
