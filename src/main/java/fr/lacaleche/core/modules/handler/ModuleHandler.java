package fr.lacaleche.core.modules.handler;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.Logger;

import java.util.*;
import java.util.stream.Stream;


/**
 * Handler for all modules used in applications
 *
 * @author Malo ALLAIN
 * @since 1.0.0
 *
 * */
public class ModuleHandler implements IModuleHandler {

    private Map<Class<? extends IModule>, IModule> modules = new HashMap<>();

    public ModuleHandler() {
        Core.get().getCentralModuleManager().getHandlersList().add(this);
    }

    @Override
    public void shutdown() {
        Core.get().getCentralModuleManager().getHandlersList().remove(this);
    }

    @Override
    public void enableModule(IModule module) {
        if (module.isEnabled()) return;

        String name = module.getClass().getSimpleName().replace("Module", "");

        if (Core.get().getCentralModuleManager().moduleEnabled(module.getClass()) || modules.containsKey(module.getClass())) {
            Logger.warn("Module %s is already enabled".formatted(name));
            return;
        }

        modules.put(module.getClass(), module);
    
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        String source = elems[4].getClassName();
        source = source.startsWith("fr.lacaleche.core") ? elems[5].getClassName().split("\\.")[2] : source.split("\\.")[2];
        
        Logger.customDebug(source, "Enabling module : " + name);
        module.onEnable();
        module.registerSql();
        module.registerPackets();
        module.registerFeatures();
        module.registerListeners();
        module.registerCommands();
        module.registerRecipes();

        module.setEnabled(true);
    }

    @Override
    public void disableModule(IModule module) {
        if (!module.isEnabled()) return;

        String name = module.getClass().getSimpleName().replace("Module", "");
        modules.remove(module.getClass());

        Logger.customDebug("Disabling module : " + name);
        module.onDisable();

        module.setEnabled(false);
    }

    @Override
    public void reloadModule(IModule module) {
        module.onReload();
    }

    @Override
    public void reloadModules() {
        Stream<IModule> streamToRemove = this.getModules().values().stream();
        streamToRemove.toList().forEach(this::reloadModule);
    }

    @Override
    public void reloadModulesExcept(IModule... excepts) {
        Stream<IModule> streamToRemove = this.getModules().values().stream().filter(m -> Arrays.stream(excepts).noneMatch(e -> e.getClass().equals(m.getClass())));
        streamToRemove.toList().forEach(this::reloadModule);
    }

    @Override
    public void enableSuccess() {
        getModules().values().forEach(IModule::onEnableFinish);
    }
    
    @Override
    public void disableAllModules() {
        List<IModule> modulesToDisable = new ArrayList<>(modules.values());
        modulesToDisable.forEach(this::disableModule);
    }

    @Override
    public Map<Class<? extends IModule>, IModule> getModules() {
        return modules;
    }

    @Override
    public <T> T getModule(Class<T> module) {
        return (T) getModules().getOrDefault(module, null);
    }

    @Override
    public IModule getShortPackageModule(String shortPackage) {
        return this.getModules().values().stream().filter(m -> CalecheDebug.shortPackage(m.getClass().getName()).equalsIgnoreCase(shortPackage)).findFirst().orElse(null);
    }

    @Override
    public IModule getPackageModule(String packageName) {
        return this.getModules().values().stream().filter(m -> m.getClass().getName().equalsIgnoreCase(packageName)).findFirst().orElse(null);
    }

    @Override
    public IModule getModule(String moduleName) {
        return this.getModules().values().stream().filter(m -> m.getClass().getSimpleName().equalsIgnoreCase(moduleName)).findFirst().orElse(null);
    }

    @Override
    public IModule getAnyModule(String module) {
        IModule foundedModule = this.getShortPackageModule(module);
        if (foundedModule == null) foundedModule = this.getPackageModule(module);
        if (foundedModule == null) foundedModule = this.getModule(module);
        return foundedModule;
    }
}
