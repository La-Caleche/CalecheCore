package fr.lacaleche.core.modules.interfaces;

public interface IModuleManager {

    /**
     * Abstract function called to enable all module that will be used
     *
     * @since 1.0.0
     */
    void enableAllModules();

    /**
     * Store instance of a specific module
     * Then call each parent function of specified module
     *
     * @since 1.0.0
     *
     * @param module instance of IModule
     * @see IModule
     */
    void enableModule(IModule module);
    
    /**
     * Function called to start all modules
     *
     * @since 1.0.0
     */
    void start();

}
