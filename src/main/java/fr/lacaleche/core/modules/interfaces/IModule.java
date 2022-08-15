package fr.lacaleche.core.modules.interfaces;

import java.util.Map;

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
     * This method is called after all module is enabled.
     *
     * @since 1.0.0
     * */
    void onEnableFinish();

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
     * TODO
     * */
    Map<ModuleFeature, Boolean> getFeatures();

    /**
     * TODO
     * */
    void registerNewFeature(ModuleFeature feature);

    /**
     * TODO
     * */
    void unregisterFeature(ModuleFeature feature);

    /**
     * TODO
     * */
    void enableFeature(ModuleFeature feature);

    /**
     * TODO
     * */
    void disableFeature(ModuleFeature feature);

    /**
     * TODO
     * */
    boolean isFeatureEnabled(ModuleFeature feature);

    /**
     * TODO
     * */
    boolean isFeatureDisabled(ModuleFeature feature);

    /**
     * TODO
     * */
    void toggleFeature(ModuleFeature feature);

    /**
     * TODO
     * */
    void toggleFeature(ModuleFeature feature, boolean value);

    /**
     * TODO
     * */
    void enableAllFeatures();

    /**
     * TODO
     * */
    void disableAllFeatures();

    /**
     * TODO
     * */
    ModuleFeature getFeatureByName(String name);

    /**
     * TODO
     * */
    IModuleHandler getHandler();

}
