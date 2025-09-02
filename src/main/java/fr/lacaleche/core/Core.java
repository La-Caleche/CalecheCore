package fr.lacaleche.core;

import fr.lacaleche.core.commands.interfaces.CoreCommandManager;
import fr.lacaleche.core.databases.generic.interfaces.Database;
import fr.lacaleche.core.databases.generic.interfaces.ModelManager;
import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.ClassMatcher;
import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.models.clients.CoreClient;
import fr.lacaleche.core.models.i18n.builder.TranslationBuilder;
import fr.lacaleche.core.models.i18n.interfaces.Locale;
import fr.lacaleche.core.modules.interfaces.ICentralModuleManager;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.tasks.interfaces.Task;
import fr.lacaleche.core.tasks.interfaces.TaskManager;
import fr.lacaleche.core.utils.Callback;
import fr.lacaleche.core.utils.redis.JedisFactory;
import fr.lacaleche.core.utils.redis.packet.PacketManager;
import fr.lacaleche.core.utils.redis.packet.transaction.interfaces.ITransactionManager;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import fr.lacaleche.core.utils.settings.CoreSettings;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.io.File;
import java.util.List;
import java.util.UUID;

public interface Core {

    String VERSION = "@VERSION@";

    /**
     * TODO
     *
     */
    JedisFactory getJedisFactory();

    /**
     * TODO
     *
     */
    void registerJedisFactory(JedisFactory factory);

    /**
     * TODO
     *
     */
    PacketManager getPacketManager();

    /**
     * TODO
     *
     */
    ModelManager getModelManager();

    /**
     * TODO
     *
     */
    <T> T getDatabase();

    /**
     * TODO
     *
     */
    void setDatabase(Database dbManager);

    /**
     * Get listener manager that manage modules listeners
     *
     * @since 1.0.0
     *
     *
     */
    <T extends IListenerManager> T getListenerManager();

    /**
     * TODO
     *
     */
    void setListenerManager(IListenerManager manager);

    /**
     * Get transaction manager that manage transactions
     *
     * @since 1.0.0
     *
     *
     */
    ITransactionManager getTransactionManager();

    /**
     * TODO
     *
     */
    void setTransactionManager(ITransactionManager manager);

    /**
     * TODO
     *
     */
    ICentralModuleManager getCentralModuleManager();

    /**
     * TODO
     */
    TaskManager getTaskManager();

    /**
     * TODO
     */
    void setTaskManager(TaskManager taskManager);

    /**
     * Get command manager that manager modules commands
     *
     * @return a Cloud 2 Command Manager
     * @since 1.0.0
     */
    CoreCommandManager<?> getCommandManager();

    /**
     * TODO
     */
    <C> void setCommandManager(CoreCommandManager<C> commandManager);

    /**
     * TODO
     */
    ClassMatcher getClassMatcher();

    /**
     * TODO
     *
     */
    void registerChild(Object child);

    /**
     * TODO
     *
     */
    List<Object> getChilds();

    /**
     * TODO
     *
     */
    SentryAPI getSentry();

    /**
     * Get logger
     *
     * @param child source of log
     * @return instance of child plugin logger
     * @since 1.0.0
     *
     */
    Logger getLogger(String color, String child);

    /**
     * Get logger
     *
     * @return instance of child plugin logger
     * @since 1.0.0
     *
     */
    Logger getLogger(String color);

    /**
     * TODO
     *
     */
    boolean isDisabling();

    /**
     * TODO
     *
     */
    void setDisabling(boolean disabling);

    /**
     * TODO
     */
    Locale<? extends TranslationBuilder<?>> getDefaultLocale();

    /**
     * TODO
     */
    @NonNull
    <C> Locale<? extends TranslationBuilder<?>> getLocale(C recipient);

    /**
     * TODO
     */
    @Nullable
    <C> CoreClient<?, ?> getClient(C recipient);

    /**
     * TODO
     */
    @Nullable
    CoreClient<?, ?> getClient(UUID uuid);

    /**
     * TODO
     */
    @Nullable
    CoreClient<?, ?> getClientById(int id);

    /**
     * TODO
     */
    @Nullable
    CoreClient<?, ?> instanciateClient(UUID uuid, String username);

    /**
     * TODO
     */
    void setShutdownHook(Runnable hook);

    /**
     * TODO
     */
    Runnable getShutdownHook();

    /**
     * TODO
     */
    void shutdown();

    /**
     * TODO
     */
    void shutdown(String reason);

    /**
     * TODO
     *
     */
    CoreSettings conf();

    /**
     * TODO
     *
     */
    File getDirectory(String path);

    /**
     * TODO
     *
     */
    File getFile(File directory, String path);

    /**
     * TODO
     *
     */
    File getFile(String path);

    /**
     * TODO
     *
     */
    File overwriteDirectory(String path);

    /**
     * TODO
     *
     */
    boolean isMainThread();

    static <T> T getModule(Class<T> module) {
        return CoreImpl.getCore().getCentralModuleManager().getModule(module);
    }

    static Task runAsync(Callback<Task> callback) {
        return get().getTaskManager().newTask(builder -> builder.run(callback::done).async(true));
    }

    static Task runSync(Callback<Task> callback) {
        return get().getTaskManager().newTask(builder -> builder.run(callback::done));
    }

    static Task runAsyncNow(Callback<Task> callback) {
        return get().getTaskManager().newTask(builder -> builder.run(callback::done).async(true).executeNow(true));
    }

    static <T> Class<? extends T> matchClass(Class<T> clazz) {
        return get().getClassMatcher().match(clazz);
    }

    static <T, R> Class<R> matchClass(Class<T> clazz, Class<R> returnType) {
        if (returnType == null) throw new IllegalArgumentException("Return type cannot be null");
        if (!returnType.isAssignableFrom(clazz)) {
            throw new IllegalArgumentException("Return type " + returnType.getName() + " is not assignable from " + clazz.getName());
        }
        @SuppressWarnings("unchecked") Class<R> result = (Class<R>) get().getClassMatcher().match(clazz);
        if (result == null) {
            throw new IllegalArgumentException("No match found for class " + clazz.getName() + " with return type " + returnType.getName());
        }
        return result;
    }

    static Core get() {
        return CoreImpl.getCore();
    }

    /**
     * TODO
     *
     */
    enum AppType {

        PAPER,
        PROXY,
        OTHER

    }

}
