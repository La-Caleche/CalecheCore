package fr.lacaleche.core.modules.interfaces;

/**
 * Interface containing all default module functions
 *
 * @author Malo ALLAIN
 * @since 1.0.0
 */
public interface IModule {
    
    /**
     * Function called on enable of the module
     *
     * @since 1.0.0
     * */
    void onEnable();
    
    /**
     * Function called when modules are fully enabled.
     * This method is called after all module and plus are enabled.
     *
     * @since 1.0.0
     * */
    void ready();

    /**
     * Function called at the disable of a module
     *
     * @since 1.0.0
     * */
    void onDisable();

    /**
     * Function called to reload a module
     *
     * @since 1.0.0
     * */
    void onReload();

    /**
     * TODO
     * */
    void registerFeatures();

    /**
     * Function called to register all commands used by the module
     *
     * @since 1.0.0
     * */
    void registerCommands();

    /**
     * Function called to register all event listeners used by the module
     * */
    void registerListeners();

    /**
     * TODO
     * */
    void registerPackets();

    /**
     * TODO
     * */
    void registerSql();

    /**
     * TODO
     * */
    void registerRecipes();

    /**
     * Function called to register all adventure placeholders used by the module
     *
     * @since 1.0.0
     * */
    void registerPlaceholders();

    /**
     * TODO
     * */
    void setFeatureManager(IFeatureManager featureManager);

    /**
     * TODO
     * */
    boolean locked();

    /**
     * TODO
     * */
    boolean featuresLocked();

    /**
     * TODO
     * */
    boolean disableLocked();

    /**
     * TODO
     * */
    boolean isEnabled();

    /**
     * TODO
     * */
    void setEnabled(boolean enabled);

    /**
     * TODO
     * */
    IFeatureManager getFeatureManager();

    /**
     * TODO
     * */
    IModuleHandler getHandler();

    /**
     * TODO
     * */
    void setHandler(IModuleHandler handler);

}
