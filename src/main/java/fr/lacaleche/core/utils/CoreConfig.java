package fr.lacaleche.core.utils;

import fr.lacaleche.core.utils.logger.Logger;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.IOException;
import java.nio.file.Path;

public class CoreConfig {

    private final ConfigurationNode config;
    private final YamlConfigurationLoader loader;

    public CoreConfig() {
        ConfigurationNode tmpConfig = null;
        this.loader = YamlConfigurationLoader.builder()
                .path(Path.of("caleche.yml"))
                .build();

        try {
            tmpConfig = loader.load();
        } catch (IOException exception) {
            System.err.println("Failed to load caleche configuration file.");
            exception.printStackTrace();
            throw new RuntimeException("Failed to load caleche configuration file", exception);
        }

        this.config = tmpConfig;
    }

    public ConfigurationNode root() {
        return config;
    }

    public void save() {
        try {
            loader.save(config);
        } catch (IOException exception) {
            Logger.catchThrowable("Failed to save caleche configuration file.", exception);
            System.exit(-1);
        }
    }

}
