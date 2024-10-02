package fr.lacaleche.core.modules.interfaces;

public interface IModuleInitializer {

    /**
     * Abstract function called to enable all module that will be used
     *
     * @since 1.0.0
     */
    void init(IModuleHandler manager);

}
