package fr.lacaleche.core.modules.interfaces;

import java.util.Map;

/**
 * @author Malo ALLAIN
 * @since 1.0.0
 */
public interface IModuleHandler {

    /**
     * Store instance of a specific module
     * Then call each parent function of specified module
     *
     * @since 1.0.0
     *
     * @param module instance of IModule
     * @see IModule
     */
    void enableModule(IModule<?> module);
    
    /**
     * Disable specified module and reenable it
     *
     * @since 1.0.0
     *
     * @param module instance of IModule
     * @see IModule
     */
    void reloadModule(IModule<?> module);
    
    /**
     * Call enableFinish for each modules
     *
     * @since 1.0.0
     */
    void enableSuccess();
    
    /**
     * Disable all module previously stored and enabled
     *
     * @since 1.0.0
     */
    void disableAllModules();

    /**
     * Return all modules stored and enabled
     *
     * @since 1.0.0
     *
     * @return an map of all enabled modules linked to their module name
     * */
    Map<Class<? extends IModule>, IModule<?>> getModules();

    /**
     * Return specific module search by name
     *
     * @since 1.0.0
     *
     * @param module class module of the searched module
     *
     * @return module stored in the enabled modules map
     * */
    <T> T getModule(Class<T> module);

}
