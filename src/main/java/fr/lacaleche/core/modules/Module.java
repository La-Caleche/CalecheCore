package fr.lacaleche.core.modules;

import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.modules.interfaces.ModuleFeature;
import fr.lacaleche.core.utils.Logger;

import java.util.HashMap;
import java.util.Map;

public class Module implements IModule {

    private IModuleHandler handler;
    private Map<ModuleFeature, Boolean> features;

    public Module(IModuleHandler handler) {
        this.handler = handler;
        this.features = new HashMap<>();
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
    public Map<ModuleFeature, Boolean> getFeatures() {
        return features;
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public void registerNewFeature(ModuleFeature feature) {
        if (registered(feature)) return;

        features.put(feature, false);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public void unregisterFeature(ModuleFeature feature) {
        if (!registered(feature)) return;

        features.remove(feature);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public void enableFeature(ModuleFeature feature) {
        if (registered(feature)) return;

        features.put(feature, true);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public void disableFeature(ModuleFeature feature) {
        if (!registered(feature)) return;

        features.put(feature, false);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public boolean isFeatureEnabled(ModuleFeature feature) {
        return registered(feature) && features.get(feature);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public boolean isFeatureDisabled(ModuleFeature feature) {
        return registered(feature) && !features.get(feature);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public void toggleFeature(ModuleFeature feature) {
        if (!registered(feature)) return;

        features.put(feature, !features.get(feature));
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public void toggleFeature(ModuleFeature feature, boolean value) {
        if (!registered(feature)) return;

        features.put(feature, value);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public void enableAllFeatures() {
        features.forEach((feature, enabled) -> features.put(feature, true));
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public void disableAllFeatures() {
        features.forEach((feature, enabled) -> features.put(feature, false));
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public ModuleFeature getFeatureByName(String name) {
        return this.features.keySet().stream().filter(feature -> feature.toString().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    private boolean registered(ModuleFeature feature) {
        return features.containsKey(feature);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public IModuleHandler getHandler() {
        return this.handler;
    }
}
