package fr.lacaleche.core.modules;

import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;

public class Module implements IModule {

    private IModuleHandler handler;

    public Module(IModuleHandler handler) {
        this.handler = handler;
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public void onEnable() {}
    
    /**
     * {@inheritDoc}
     * */
    @Override
    public void onEnableFinish() {}

    /**
     * {@inheritDoc}
     * */
    @Override
    public void onDisable() {}

    /**
     * {@inheritDoc}
     * */
    @Override
    public void onReload() {}

    /**
     * {@inheritDoc}
     * */
    @Override
    public void registerCommands() {}

    /**
     * {@inheritDoc}
     * */
    @Override
    public void registerListeners() {}

    /**
     * {@inheritDoc}
     * */
    @Override
    public void registerPackets() {}

    /**
     * {@inheritDoc}
     * */
    @Override
    public void registerSql() {}

    /**
     * {@inheritDoc}
     * */
    @Override
    public void registerRecipes() {}

    /**
     * {@inheritDoc}
     * */
    @Override
    public IModuleHandler getHandler() {
        return this.handler;
    }
}
