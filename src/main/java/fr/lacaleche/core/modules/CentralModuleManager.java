package fr.lacaleche.core.modules;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.modules.annotations.AModule;
import fr.lacaleche.core.modules.enums.ModuleTarget;
import fr.lacaleche.core.modules.interfaces.ICentralModuleManager;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;
import org.reflections.util.ClasspathHelper;
import org.reflections.util.ConfigurationBuilder;
import org.reflections.util.FilterBuilder;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CentralModuleManager implements ICentralModuleManager {

    private List<IModuleHandler> handlersList = new ArrayList<>();
    private Set<Class<? extends IModule>> availableModules;

    /*
     *
     * ENABLE MODULES
     *
     */

    @Override
    public void enableModule(IModuleHandler handler, Class<? extends IModule> moduleClazz) {
        handler.enableModule(this.instantiateModule(moduleClazz, handler));
    }

    @Override
    public void enableModules(IModuleHandler handler) {
        Stream<Class<? extends IModule>> streamToRemove = this.getDisabledModules().stream();
        streamToRemove.toList().forEach(aClass -> this.enableModule(handler, aClass));
    }

    @Override
    public void enableModulesExcept(IModuleHandler handler, List<Class<? extends IModule>> excepts) {
        Stream<Class<? extends IModule>> streamToRemove = this.getDisabledModules().stream().filter(m -> excepts.stream().noneMatch(e -> e == m));
        streamToRemove.toList().forEach(aClass -> this.enableModule(handler, aClass));
    }

    private IModule instantiateModule(Class<? extends IModule> moduleClazz, IModuleHandler handler) {
        try {
            return moduleClazz.getConstructor(IModuleHandler.class).newInstance(handler);
        } catch (Exception e) {
            SentryAPIImpl.getInstance().captureException(e);
            return null;
        }
    }

    /*
     *
     * DISABLE MODULES
     *
     */

    @Override
    public void disableModule(IModule module) {
        module.getHandler().disableModule(module);
    }

    @Override
    public void disableModules() {
        Stream<IModule> streamToRemove = this.getModules().values().stream();
        streamToRemove.toList().forEach(this::disableModule);
    }

    @Override
    public void disableModulesExcept(IModule... excepts) {
        Stream<IModule> streamToRemove = this.getModules().values().stream().filter(m -> Arrays.stream(excepts).noneMatch(e -> e.getClass().equals(m.getClass())));
        streamToRemove.toList().forEach(this::disableModule);
    }

    /*
     *
     * RELOAD MODULES
     *
     */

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

    /*
     *
     * GET MODULES
     *
     */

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
    public Class<? extends IModule> getShortPackageAvailableModule(String shortPackage) {
        return this.getAvailableModules().stream().filter(m -> CalecheDebug.shortPackage(m.getName()).equalsIgnoreCase(shortPackage)).findFirst().orElse(null);
    }

    @Override
    public Class<? extends IModule> getPackageAvailableModule(String packageName) {
        return this.getAvailableModules().stream().filter(m -> m.getName().equalsIgnoreCase(packageName)).findFirst().orElse(null);
    }

    @Override
    public Class<? extends IModule> getAvailableModule(String moduleName) {
        return this.getAvailableModules().stream().filter(m -> m.getSimpleName().equalsIgnoreCase(moduleName)).findFirst().orElse(null);
    }

    @Override
    public Class<? extends IModule> getAnyAvailableModule(String module) {
        Class<? extends IModule> foundedModule = this.getShortPackageAvailableModule(module);
        if (foundedModule == null) foundedModule = this.getPackageAvailableModule(module);
        if (foundedModule == null) foundedModule = this.getAvailableModule(module);
        return foundedModule;
    }

    @Override
    public List<IModuleHandler> getHandlersList() {
        return handlersList;
    }

    @Override
    public Set<Class<? extends IModule>> getAvailableModules() {
        if (this.availableModules == null) {
            List<ClassLoader> classLoadersList = new LinkedList<ClassLoader>();
            classLoadersList.add(ClasspathHelper.contextClassLoader());
            classLoadersList.add(ClasspathHelper.staticClassLoader());
            CalecheCore.get().getChilds().forEach(o -> classLoadersList.add(o.getClass().getClassLoader()));

            Reflections reflections = new Reflections(new ConfigurationBuilder()
                    .setScanners(Scanners.SubTypes, Scanners.Resources)
                    .setUrls(ClasspathHelper.forClassLoader(classLoadersList.toArray(new ClassLoader[0])))
                    .filterInputsBy(new FilterBuilder().includePackage("fr.lacaleche")));

            Set<Class<? extends IModule>> set = reflections.getSubTypesOf(IModule.class);
            this.availableModules = set.stream().map(aClass -> {
                if (!aClass.isAnnotationPresent(AModule.class)) return null;

                AModule annotation = aClass.getAnnotation(AModule.class);
                if (annotation.target() == ModuleTarget.ALL) return aClass;
                else if (annotation.target() == ModuleTarget.BUKKIT && CalecheCore.get().getAppType() == CalecheCore.AppType.BUKKIT) return aClass;
                else if (annotation.target() == ModuleTarget.BUNGEE && CalecheCore.get().getAppType() == CalecheCore.AppType.BUNGEE) return aClass;
                else if (annotation.target() == ModuleTarget.OTHER && CalecheCore.get().getAppType() == CalecheCore.AppType.OTHER) return aClass;

                return null;
            }).filter(Objects::nonNull).collect(Collectors.toSet());
        }

        return availableModules;
    }

    @Override
    public Set<Class<? extends IModule>> getDisabledModules() {
        return this.getAvailableModules().stream().filter(m -> !this.getModules().containsKey(m)).collect(Collectors.toSet());
    }

    @Override
    public Set<Class<? extends IModule>> getEnabledModules() {
        return this.getModules().keySet();
    }

    @Override
    public boolean moduleEnabled(Class<? extends IModule> module) {
        return this.getEnabledModules().contains(module);
    }
}
