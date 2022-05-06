package fr.lacaleche.core.modules;

import fr.lacaleche.core.modules.interfaces.ICentralModuleManager;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.colors.AsciiColors;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CentralModuleManager implements ICentralModuleManager {

    private List<IModuleHandler> handlersList = new ArrayList<>();

    @Override
    public void reloadModule(IModule module) {
        module.getHandler().reloadModule(module);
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
    public Map<Class<? extends IModule>, IModule> getModules() {
        return this.getHandlersList().stream().flatMap(h -> h.getModules().values().stream()).collect(java.util.stream.Collectors.toMap(IModule::getClass, m -> m));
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

    @Override
    public List<IModuleHandler> getHandlersList() {
        return handlersList;
    }

    @Override
    public boolean moduleExist(Class<? extends IModule> module) {
        return this.getModules().containsKey(module);
    }
}
