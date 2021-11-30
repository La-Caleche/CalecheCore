package fr.lacaleche.core.modules;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.interfaces.IModuleManager;

public abstract class ModuleManager implements IModuleManager {

    @Override
    public void enableModule(IModule module) {
        CalecheCore.get().getModuleHandler().enableModule(module);
    }
    
    @Override
    public void start() {
        this.enableAllModules();
        CalecheCore.get().getModuleHandler().enableSuccess();
    }

}
