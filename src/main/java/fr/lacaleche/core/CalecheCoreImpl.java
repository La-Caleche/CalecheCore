package fr.lacaleche.core;

import fr.lacaleche.core.utils.jyaml.Config;

public class CalecheCoreImpl implements CalecheCore {

    private static CalecheCore core;

    private Config config;

    public CalecheCoreImpl() {
        core = this;

    }

    @Override
    public Config getConfig() {
        return config;
    }

    @Override
    public boolean inDev() {
        return getConfig().getBoolean("dev", false);
    }

    public static CalecheCore getCore() {
        if (validateCore())
            return core;
        else return new CalecheCoreImpl();
    }

    private static boolean validateCore() {
        if (core == null) return false;
        return true;
    }

}
