package fr.lacaleche.core.modules.interfaces;

import java.util.List;
import java.util.Map;

public interface ICentralModuleManager {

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
     * Return all modules stored and enabled
     *
     * @since 1.0.0
     *
     * @return an map of all enabled modules linked to their module name
     * */
    Map<Class<? extends IModule>, IModule> getModules();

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

    /**
     * TODO
     * */
    List<IModuleHandler> getHandlersList();

    /**
     * TODO
     * */
    boolean moduleExist(Class<? extends IModule> module);

}
