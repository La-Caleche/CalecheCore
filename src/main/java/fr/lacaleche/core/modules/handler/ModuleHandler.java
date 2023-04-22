package fr.lacaleche.core.modules.handler;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.commons.pairs.IPair;
import fr.lacaleche.core.utils.commons.pairs.Pair;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.logger.Source;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * Handler for all modules used in applications
 *
 * @author Malo ALLAIN
 * @since 1.0.0
 */
public class ModuleHandler implements IModuleHandler {

    private Map<Integer, IPair<Class<? extends IModule>, IModule>> modules = new HashMap<>();
    private int index = 0;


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

        if (Core.get().getCentralModuleManager().moduleEnabled(module.getClass()) || modules.values().stream().anyMatch(m -> m.getLeft() == module.getClass())) {
            Logger.warn("Module %s is already enabled", name);
            return;
        }

        modules.put(index, new Pair<>(module.getClass(), module));

        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        String source = elems[4].getClassName();
        source = source.startsWith("fr.lacaleche.core") ? elems[5].getClassName().split("\\.")[2] : source.split("\\.")[2];

        Logger.customDebug(Source.at(source), "┌ Enabling %s", name);
        Logger.customDebug(Source.at(source), "│ \uD83D\uDF84 %s#onEnable()", name);
        module.onEnable();
        Logger.customDebug(Source.at(source), "│ \uD83D\uDF84 %s#registerSql()", name);
        module.registerSql();
        Logger.customDebug(Source.at(source), "│ \uD83D\uDF84 %s#registerPackets()", name);
        module.registerPackets();
        Logger.customDebug(Source.at(source), "│ \uD83D\uDF84 %s#registerFeatures()", name);
        module.registerFeatures();
        Logger.customDebug(Source.at(source), "│ \uD83D\uDF84 %s#registerListeners()", name);
        module.registerListeners();
        Logger.customDebug(Source.at(source), "│ \uD83D\uDF84 %s#registerCommands()", name);
        module.registerCommands();
        Logger.customDebug(Source.at(source), "│ \uD83D\uDF84 %s#registerRecipes()", name);
        module.registerRecipes();
        Logger.customDebug(Source.at(source), "│ \uD83D\uDF84 %s#registerPlaceholders()", name);
        module.registerPlaceholders();

        Logger.customDebug(Source.at(source), "└ %s enabled", name);
        module.setEnabled(true);
        index++;
    }

    @Override
    public void disableModule(IModule module) {
        if (!module.isEnabled() || module.disableLocked()) return;

        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        String source = elems[4].getClassName();
        source = source.startsWith("fr.lacaleche.core") ? elems[5].getClassName().split("\\.")[2] : source.split("\\.")[2];

        String name = module.getClass().getSimpleName().replace("Module", "");
        modules.values().removeIf(m -> m.getLeft() == module.getClass());

        Logger.customDebug(Source.at(source), "┌ Disabling %s", name);
        Logger.customDebug(Source.at(source), "│ \uD83D\uDF84 %s#onDisable()", name);
        module.onDisable();

        Logger.customDebug(Source.at(source), "└ %s disabled", name);
        module.setEnabled(false);
        index--;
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
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        String source = elems[4].getClassName();
        final String finalSource = source.startsWith("fr.lacaleche.core") ? elems[5].getClassName().split("\\.")[2] : source.split("\\.")[2];

        List<IModule> sortedValues = this.getModulesWithIndex().entrySet()
                .stream()
                .sorted((entry1, entry2) -> Integer.compare(entry2.getKey(), entry1.getKey()))
                .map(entry -> entry.getValue().getRight()).toList();

        sortedValues.forEach(m -> {
            if (m.isEnabled()) {
                String moduleName = m.getClass().getSimpleName().replace("Module", "");
                Logger.customDebug(Source.at(finalSource), "\uD83D\uDF84 %s#onEnableFinish()", moduleName);
                m.onEnableFinish();
            }
        });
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
