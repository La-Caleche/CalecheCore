package fr.lacaleche.core.utils.settings;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.CoreConfig;
import fr.lacaleche.core.utils.DebugFlag;

import java.util.Map;

public interface CoreSettings {

    /**
     * TODO
     * */
    CoreConfig getConfig();

    /**
     * TODO
     * */
    String getPrefixFormat();

    /**
     * TODO
     * */
    void setPrefixFormat(String prefixFormat);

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
    String getMainRedisChannel();

    /**
     * TODO
     * */
    Core.AppType getAppType();

    /**
     * TODO
     * */
    void setAppType(Core.AppType appType);

    /**
     * TODO
     * */
    String instanceHash();

    /**
     * TODO
     * */
    Map<String, String> confValues();

}
