package fr.lacaleche.core.modules;

import fr.lacaleche.core.modules.annotations.AModule;
import fr.lacaleche.core.modules.interfaces.IFeatureManager;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;

public class Module implements IModule {

    private IModuleHandler handler;
    private IFeatureManager featureManager;

    private boolean enabled;

    public Module() {
        this.enabled = false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onEnable() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void ready() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onDisable() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onReload() {
        this.onDisable();
        this.onEnable();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void registerFeatures() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void registerCommands() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void registerListeners() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void registerPackets() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void registerSql() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void registerRecipes() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void registerPlaceholders() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setFeatureManager(IFeatureManager featureManager) {
        this.featureManager = featureManager;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean locked() {
        AModule annotation = this.getClass().getAnnotation(AModule.class);
        if (annotation != null) return annotation.locked();
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean featuresLocked() {
        AModule annotation = this.getClass().getAnnotation(AModule.class);
        if (annotation != null) return annotation.featuresLocked();
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean disableLocked() {
        AModule annotation = this.getClass().getAnnotation(AModule.class);
        if (annotation != null) return annotation.disableLocked();
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public IFeatureManager getFeatureManager() {
        return this.featureManager;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public IModuleHandler getHandler() {
        return this.handler;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setHandler(IModuleHandler handler) {
        if (this.handler != null) throw new IllegalStateException("Handler already set");
        this.handler = handler;
    }
}
