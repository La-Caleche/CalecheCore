package fr.lacaleche.core.modules.handler;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.commons.pairs.IPair;
import fr.lacaleche.core.utils.commons.pairs.Pair;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.logger.Source;

import java.util.*;
import java.util.stream.Stream;

/**
 * Handler for all modules used in applications
 *
 * @author Malo ALLAIN
 * @since 1.0.0
 */
public abstract class ModuleHandler implements IModuleHandler {

    protected Map<Integer, IPair<Class<? extends IModule>, IModule>> modules = new HashMap<>();
    protected int index = 0;

    public ModuleHandler() {
        Core.get().getCentralModuleManager().getHandlersList().add(this);
    }

    @Override
    public void shutdown() {
        Core.get().getCentralModuleManager().getHandlersList().remove(this);
    }

    @Override
    public boolean enableModule(IModule module) {
        if (module.isEnabled()) return false;

        String name = module.getClass().getSimpleName().replace("Module", "");

        if (Core.get().getCentralModuleManager().moduleEnabled(module.getClass()) || modules.values().stream().anyMatch(m -> m.getLeft() == module.getClass())) {
            Logger.warning(Source.searchClass(), "Module %s is already enabled", name);
            return false;
        }

        try {
            modules.put(index, new Pair<>(module.getClass(), module));
            module.setHandler(this);

            Logger.debug(Source.searchClass(), "┌ Enabling %s", name);
            Logger.debug(Source.searchClass(), "│ \uD83D\uDF84 %s#onEnable()", name);
            module.onEnable();
            Logger.debug(Source.searchClass(), "│ \uD83D\uDF84 %s#registerSql()", name);
            module.registerSql();
            Logger.debug(Source.searchClass(), "│ \uD83D\uDF84 %s#registerPackets()", name);
            module.registerPackets();
            Logger.debug(Source.searchClass(), "│ \uD83D\uDF84 %s#registerFeatures()", name);
            module.registerFeatures();
            Logger.debug(Source.searchClass(), "│ \uD83D\uDF84 %s#registerListeners()", name);
            module.registerListeners();
            Logger.debug(Source.searchClass(), "│ \uD83D\uDF84 %s#registerCommands()", name);
            module.registerCommands();
            Logger.debug(Source.searchClass(), "│ \uD83D\uDF84 %s#registerRecipes()", name);
            module.registerRecipes();
            Logger.debug(Source.searchClass(), "│ \uD83D\uDF84 %s#registerPlaceholders()", name);
            module.registerPlaceholders();

            Logger.debug(Source.searchClass(), "└ %s enabled", name);
            module.setEnabled(true);
            index++;
        } catch (Exception exception) {
            Logger.catchThrowable(Source.searchClass(), "An error occurred while enabling module %s", exception, name);
            modules.values().removeIf(m -> m.getLeft() == module.getClass());
            return false;
        }

        return true;
    }

    @Override
    public void disableModule(IModule module) {
        try {
            if (!module.isEnabled() || module.disableLocked()) return;

            String name = module.getClass().getSimpleName().replace("Module", "");
            modules.values().removeIf(m -> m.getLeft() == module.getClass());

            Logger.debug(Source.searchClass(), "┌ Disabling %s", name);
            Logger.debug(Source.searchClass(), "│ \uD83D\uDF84 %s#onDisable()", name);
            module.onDisable();

            Logger.debug(Source.searchClass(), "└ %s disabled", name);
            module.setEnabled(false);
            index--;

            Core.get().getCommandManager().unregisterModuleCommands(module);
            Core.get().<IListenerManager>getListenerManager().unregisterCustomListeners(module);
        } catch (Exception exception) {
            Logger.catchThrowable(Source.searchClass(), "An error occurred while disabling module %s", exception, module.getClass().getSimpleName());
        }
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
    public void ready() {
        Source cachedFrom = Source.searchClass();
        List<IModule> sortedValues = this.getModulesWithIndex().entrySet()
                .stream()
                .sorted((entry1, entry2) -> Integer.compare(entry2.getKey(), entry1.getKey()))
                .map(entry -> entry.getValue().getRight()).toList();

        Logger.debug(cachedFrom, "┌ Calling ready() for %s modules", cachedFrom.get());

        sortedValues.forEach(m -> {
            if (m.isEnabled()) {
                String moduleName = m.getClass().getSimpleName().replace("Module", "");
                Logger.debug(cachedFrom, "│ \uD83D\uDF84 %s#ready()", moduleName);
                m.ready();
            }
        });

        Logger.debug(cachedFrom, "└ %s ready !", cachedFrom.get());
    }

    @Override
    public void disableAllModules() {
        List<IModule> modulesToDisable = new ArrayList<>(this.modules.entrySet().stream().sorted(Map.Entry.comparingByKey(Comparator.reverseOrder())).map(Map.Entry::getValue).map(IPair::getRight).toList());
        modulesToDisable.forEach(this::disableModule);
    }

    @Override
    public Map<Integer, IPair<Class<? extends IModule>, IModule>> getModulesWithIndex() {
        return modules;
    }

    @Override
    public Map<Class<? extends IModule>, IModule> getModules() {
        return modules.values().stream().collect(HashMap::new, (m, v) -> m.put(v.getLeft(), v.getRight()), HashMap::putAll);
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
