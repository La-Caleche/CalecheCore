package fr.lacaleche.core.modules.annotations;

import fr.lacaleche.core.modules.enums.ModuleTarget;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface AModule {

    ModuleTarget target() default ModuleTarget.ALL;

    boolean locked() default false;

    boolean featuresLocked() default false;

    boolean disableLocked() default false;

}
