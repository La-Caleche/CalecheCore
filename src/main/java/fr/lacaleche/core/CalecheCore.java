package fr.lacaleche.core;

import fr.lacaleche.core.utils.jyaml.Config;

public interface CalecheCore {

    /**
     * TODO
     * */
    Config getConfig();

    /**
     * TODO
     * */
    boolean inDev();

    public static CalecheCore get() {
        return CalecheCoreImpl.getCore();
    }

}
