package fr.lacaleche.core.utils.settings;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.DebugFlag;
import fr.lacaleche.core.utils.Token;
import fr.lacaleche.core.utils.jyaml.Config;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CoreSettingsImpl implements CoreSettings {

    private final Config config;

    private final String instanceHash;
    private final List<DebugFlag> debugFlags = new ArrayList<>();

    private boolean debugEnabled = false;

    private Core.AppType appType;
    private String prefixFormat;

    private final Map<String, String> confValues;

    public CoreSettingsImpl() {
        this.config = new Config(new File("caleche.yml"));

        this.instanceHash = new Token(8, false).getToken();
        this.prefixFormat = "{{from}} ➤";

        this.confValues = new HashMap<>();
        this.confValues.put("app_name", getConfig().getString("app_name", "42"));
        this.confValues.put("host", getConfig().getString("host", new Token(8).getToken()));
        this.confValues.put("main_redis_channel", getConfig().getString("redis.main-channel", "nymbis"));
        this.confValues.put("dev", getConfig().getString("dev", "false"));
        this.confValues.put("logPackage", getConfig().getString("logPackage", "false"));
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
    public Core.AppType getAppType() {
        return appType;
    }

    @Override
    public void setAppType(Core.AppType appType) {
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
    public String instanceHash() {
        return this.instanceHash;
    }

    @Override
    public Map<String, String> confValues() {
        return this.confValues;
    }
}
