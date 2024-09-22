package fr.lacaleche.core;

import fr.lacaleche.core.databases.generic.interfaces.Database;
import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.databases.generic.interfaces.ModelManager;
import fr.lacaleche.core.modules.interfaces.ICentralModuleManager;
import fr.lacaleche.core.utils.DebugFlag;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.redis.JedisFactory;
import fr.lacaleche.core.utils.redis.packet.PacketManager;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import fr.lacaleche.core.utils.redis.packet.transaction.interfaces.ITransactionManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.List;

public interface Core {

    String version = "@VERSION@";

    /**
     * TODO
     * */
    JedisFactory getJedisFactory();

    /**
     * TODO
     * */
    PacketManager getPacketManager();

    /**
     * TODO
     * */
    Config getConfig();

    /**
     * TODO
     * */
    boolean inDev();

    /**
     * TODO
     * */
    boolean debugEnabled();

    /**
     * TODO
     */
    boolean debugFlagEnabled(DebugFlag flag);

    /**
     * TODO
     */
    void setDebugFlag(DebugFlag flag, boolean enabled);

    /**
     * TODO
     * */
    void setDebugEnabled(boolean debugEnabled);

    /**
     * TODO
     * */
    String getAppName();

    /**
     * TODO
     * */
    String getHost();

    /**
     * TODO
     * */
    String getMainRedisChannel();

    /**
     * TODO
     * */
    String getVersion();

    /**
     * TODO
     * */
    String getAppArtifact();

    /**
     * TODO
     * */
    void setAppArtifact(String appArtifact);

    /**
     * TODO
     * */
    void setVersion(String version);

    /**
     * TODO
     * */
    ModelManager getModelManager();

    /**
     * Get logger
     *
     * @since 1.0.0
     *
     * @param child source of log
     * @return instance of child plugin logger
     * */
    Logger getLogger(String color, String child);

    /**
     * Get logger
     *
     * @since 1.0.0
     *
     * @return instance of child plugin logger
     * */
    Logger getLogger(String color);

    /**
     * TODO
     * */
    <T> T getDatabase();

    /**
     * TODO
     * */
    void setDatabase(Database dbManager);

    /**
     * TODO
     * */
    void registerJedisFactory(JedisFactory factory);

    /**
     * Get listener manager that manage modules listeners
     *
     * @since 1.0.0
     *
     * */
    <T> T getListenerManager();

    /**
     * TODO
     * */
    void setListenerManager(IListenerManager manager);

    /**
     * Get transaction manager that manage transactions
     *
     * @since 1.0.0
     *
     * */
    ITransactionManager getTransactionManager();

    /**
     * TODO
     * */
    void setTransactionManager(ITransactionManager manager);

    /**
     * TODO
     * */
    void registerChild(Object child);

    /**
     * TODO
     * */
    List<Object> getChilds();

    /**
     * TODO
     * */
    SentryAPI getSentry();

    /**
     * TODO
     * */
    ICentralModuleManager getCentralModuleManager();

    /**
     * TODO
     * */
    AppType getAppType();

    /**
     * TODO
     * */
    void setAppType(AppType appType);

    /**
     * TODO
     * */
    String getPrefixFormat();

    /**
     * TODO
     * */
    boolean isDisabling();

    /**
     * TODO
     * */
    void setDisabling(boolean disabling);

    /**
     * TODO
     * */
    void setPrefixFormat(String prefixFormat);

    /**
     * TODO
     * */
    File getDirectory(String path);

    /**
     * TODO
     * */
    File getFile(File directory, String path);

    /**
     * TODO
     * */
    File getFile(String path);

    /**
     * TODO
     * */
    File overwriteDirectory(String path);

    /**
     * TODO
     * */
    File overwriteDirectory(File directory, String path);

    /**
     * TODO
     * */
    String instanceHash();

    /**
     * TODO
     * */
    boolean isMainThread();

    static Core get() {
        return CoreImpl.getCore();
    }

    static <T> T getModule(Class<T> module) {
        return CoreImpl.getCore().getCentralModuleManager().getModule(module);
    }

    /**
     * TODO
     * */
    enum AppType {

        BUKKIT,
        BUNGEE,
        OTHER,
        ARCANE_CLIENT,
        ARCANE_SERVER,
        CREATIVE_SERVER,
        CREATIVE_CLIENT

    }

}
