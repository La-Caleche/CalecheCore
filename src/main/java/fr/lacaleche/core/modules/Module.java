package fr.lacaleche.core.modules;

import fr.lacaleche.core.modules.interfaces.IModule;

public class Module<T> implements IModule<T> {

    public T sqlServer;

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
    public T getSqlServer() {return sqlServer;}

    /**
     * {@inheritDoc}
     * */
    @Override
    public void registerRecipes() {}

}
