package fr.lacaleche.core;

import fr.lacaleche.core.databases.generic.interfaces.Database;
import fr.lacaleche.core.databases.generic.interfaces.ModelManager;
import fr.lacaleche.core.databases.generic.ModelManagerImpl;
import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.modules.CentralModuleManager;
import fr.lacaleche.core.modules.interfaces.ICentralModuleManager;
import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.DebugFlag;
import fr.lacaleche.core.utils.Token;
import fr.lacaleche.core.utils.colors.AsciiColors;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.logger.Source;
import fr.lacaleche.core.utils.redis.JedisFactory;
import fr.lacaleche.core.utils.redis.packet.PacketManager;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.redis.packet.transaction.interfaces.ITransactionManager;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CoreImpl implements Core {

    private static Core core;

    private final Config config;
    private final SentryAPI sentryAPI;
    private Database database;
    private boolean disabling = false;
    private String instanceHash;

    private boolean debugEnabled = false;
    private List<DebugFlag> debugFlags = new ArrayList<>();

    private IListenerManager listenerManager;
    private ITransactionManager transactionManager;
    private JedisFactory factory;
    private final ModelManager modelManager;
    private final ICentralModuleManager centralModuleManager;
    private AppType appType;
    private String prefixFormat;

    private String appArtifact;
    private String version;

    private final Thread mainThread;

    private final List<Object> childs;

    private final Map<String, String> confValues;

    public CoreImpl() {
        core = this;

        this.instanceHash = new Token(8, false).getToken();

        this.config = new Config(new File("caleche.yml"));
        this.sentryAPI = new SentryAPIImpl();
        this.modelManager = new ModelManagerImpl();
        this.centralModuleManager = new CentralModuleManager();
        this.childs = new ArrayList<>();
        this.prefixFormat = "{{from}} ➤";

        this.confValues = new HashMap<>();
        this.confValues.put("app_name", getConfig().getString("app_name", "42"));
        this.confValues.put("host", getConfig().getString("host", new Token(8).getToken()));
        this.confValues.put("main_redis_channel", getConfig().getString("redis.main-channel", "nymbis"));
        this.confValues.put("dev", getConfig().getString("dev", "false"));
        this.confValues.put("logPackage", getConfig().getString("logPackage", "false"));

        this.mainThread = Thread.currentThread();
    }

    @Override
    public Config getConfig() {
        return config;
    }

    @Override
    public String getAppName() {
        return this.confValues.get("app_name");
    }

    @Override
    public String getHost() {
        return this.confValues.get("host");
    }

    @Override
    public String getMainRedisChannel() {
        return this.confValues.get("main_redis_channel");
    }

    @Override
    public boolean inDev() {
        return Boolean.parseBoolean(this.confValues.get("dev"));
    }

    @Override
    public boolean debugEnabled() {
        return this.debugEnabled;
    }

    @Override
    public void setDebugEnabled(boolean debugEnabled) {
        this.debugEnabled = debugEnabled;
    }

    @Override
    public boolean debugFlagEnabled(DebugFlag flag) {
        return this.debugFlags.contains(flag);
    }

    @Override
    public void setDebugFlag(DebugFlag flag, boolean enabled) {
        if (enabled) {
            if (!this.debugFlags.contains(flag)) this.debugFlags.add(flag);
        } else {
            this.debugFlags.remove(flag);
        }
    }

    @Override
    public String getVersion() {
        return this.version;
    }

    @Override
    public String getAppArtifact() {
        return this.appArtifact;
    }

    @Override
    public void setAppArtifact(String appArtifact) {
        this.appArtifact = appArtifact;
    }

    @Override
    public void setVersion(String version) {
        this.version = version;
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
        if (Boolean.parseBoolean(this.confValues.get("logPackage"))) {
            source = Source.searchFullPackage().get();
            return this.getLogger(color, source.length() >= 40 ? CalecheDebug.shortPackage(source) : source);
        }

        return this.getLogger(color, source);
    }

    @Override
    public SentryAPI getSentry() {
        return this.sentryAPI;
    }

    @Override
    public <T> T getListenerManager() {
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
    public AppType getAppType() {
        return appType;
    }

    @Override
    public void setAppType(AppType appType) {
        this.appType = appType;
    }

    @Override
    public String getPrefixFormat() {
        return prefixFormat;
    }

    @Override
    public void setPrefixFormat(String prefixFormat) {
        this.prefixFormat = prefixFormat;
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
    public File getDirectory(String path) {
        File directory = new File(path);
        if (!directory.exists()) directory.mkdirs();
        return directory;
    }

    @Override
    public File getFile(File directory, String path) {
        File tmp = new File(directory.getAbsolutePath(), path);
        File parentFolder = this.getDirectory(tmp.getParent());
        return new File(parentFolder, tmp.getName());
    }

    @Override
    public File getFile(String path) {
        File tmp = new File(path);
        File parentFolder = this.getDirectory(tmp.getParent());
        return new File(parentFolder, tmp.getName());
    }

    @Override
    public File overwriteDirectory(String path) {
        File directory = new File(path);
        try {
            if (directory.exists()) FileUtils.deleteDirectory(directory);
            directory.mkdirs();
        } catch (Exception exception) {
            SentryAPIImpl.getInstance().captureException(exception);
        }
        return directory;
    }

    @Override
    public String instanceHash() {
        return this.instanceHash;
    }

    @Override
    public File overwriteDirectory(File directory, String path) {
        return this.overwriteDirectory(new File(directory, path).getAbsolutePath());
    }

    @Override
    public boolean isMainThread() {
        return Thread.currentThread().equals(this.mainThread);
    }

    public static Core getCore() {
        if (validateCore())
            return core;
        else return new CoreImpl();
    }

    private static boolean validateCore() {
        return core != null;
    }

}
