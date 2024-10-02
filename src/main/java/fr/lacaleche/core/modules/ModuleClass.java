package fr.lacaleche.core.modules;

import fr.lacaleche.core.modules.annotations.AModule;
import fr.lacaleche.core.modules.interfaces.IModule;

public interface ModuleClass {

    Class<? extends IModule> clazz();

    default boolean locked() {
        AModule annotation = this.clazz().getAnnotation(AModule.class);
        if (annotation != null) return annotation.locked();
        return false;
    }

    static ModuleClass of(final Class<? extends IModule> clazz) {
        return () -> clazz;
    }

}
