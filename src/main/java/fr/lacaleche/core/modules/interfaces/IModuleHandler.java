package fr.lacaleche.core.modules.interfaces;

import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.commons.pairs.IPair;

import java.util.List;
import java.util.Map;

/**
 * @author Malo ALLAIN
 * @since 1.0.0
 */
public interface IModuleHandler {

    /**
     * TODO
     * */
    void shutdown();

    /**
     * Store instance of a specific module
     * Then call each parent function of specified module
     *
     * @since 1.0.0
     *
     * @param module instance of IModule
     * @see IModule
     */
    boolean enableModule(IModule module);

    /**
     * Disable specified module
     *
     * @since 1.0.0
     *
     * @param module instance of IModule
     * @see IModule
     */
    void disableModule(IModule module);

    /**
     * Disable specified module and reenable it
     *
     * @since 1.0.0
     *
     * @param module instance of IModule
     * @see IModule
     */
    void reloadModule(IModule module);

    /**
     * Disable all modules and reenable them
     *
     * @since 1.0.0
     *
     * @see IModule
     */
    void reloadModules();

    /**
     * Disable all modules and reenable them
     *
     * @since 1.0.0
     *
     * @see IModule
     */
    void reloadModulesExcept(IModule... excepts);
    
    /**
     * Call ready for each modules
     *
     * @since 1.0.0
     */
    void ready();
    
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
    Map<Class<? extends IModule>, IModule> getModules();

    /**
     * Return all modules stored and enabled with their index
     *
     * @since 1.0.0
     *
     * @return an map of all enabled modules linked to their module name
     * */
    Map<Integer, IPair<Class<? extends IModule>, IModule>> getModulesWithIndex();

    /**
     * Return specific module search by class
     *
     * @since 1.0.0
     *
     * @param module class module of the searched module
     *
     * @return module stored in the enabled modules map
     * */
    <T> T getModule(Class<T> module);

    /**
     * Return specific module search by short package
     *
     * @since 1.0.0
     *
     * @param module class module of the searched module
     *
     * @return module stored in the enabled modules map
     * */
    IModule getShortPackageModule(String module);

    /**
     * Return specific module search by package
     *
     * @since 1.0.0
     *
     * @param module class module of the searched module
     *
     * @return module stored in the enabled modules map
     * */
    IModule getPackageModule(String module);

    /**
     * Return specific module search by name
     *
     * @since 1.0.0
     *
     * @param module class module of the searched module
     *
     * @return module stored in the enabled modules map
     * */
    IModule getModule(String module);

    /**
     * Return specific module search by name, package or short package
     *
     * @since 1.0.0
     *
     * @param module class module of the searched module
     *
     * @return module stored in the enabled modules map
     * */
    IModule getAnyModule(String module);

    <T> T getParent();

}
