package fr.lacaleche.core.modules.handler;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.utils.Logger;

import java.util.HashMap;
import java.util.Map;


/**
 * Handler for all modules used in applications
 *
 * @author Malo ALLAIN
 * @since 1.0.0
 *
 * */
public class ModuleHandler implements IModuleHandler {

    private static Map<Class<? extends IModule>, IModule<?>> modules = new HashMap<>();

    @Override
    public void enableModule(IModule<?> module) {
        String name = module.getClass().getSimpleName().replace("Module", "");
        modules.putIfAbsent(module.getClass(), module);
    
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        String source = elems[4].getClassName();
        source = source.startsWith("fr.lacaleche.core") ? elems[5].getClassName().split("\\.")[2] : source.split("\\.")[2];
        
        Logger.info(source, "Enabling module : " + name);
        module.onEnable();
        module.registerSql();
        module.registerListeners();
        module.registerCommands();
        module.registerPackets();
        module.registerRecipes();
    }
    
    @Override
    public void reloadModule(IModule<?> module) {
        module.onDisable();
        this.enableModule(module);
        module.onReload();
    }
    
    @Override
    public void enableSuccess() {
        getModules().values().forEach(IModule::onEnableFinish);
    }
    
    @Override
    public void disableAllModules() {
        modules.values().forEach(IModule::onDisable);
    }

    @Override
    public Map<Class<? extends IModule>, IModule<?>> getModules() {
        return modules;
    }

    @Override
    public <T> T getModule(Class<T> module) {
        return (T) getModules().getOrDefault(module, null);
    }
    
}
