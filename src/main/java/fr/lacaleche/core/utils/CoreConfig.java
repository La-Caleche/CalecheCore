package fr.lacaleche.core.utils;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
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
            SentryAPIImpl.getInstance().captureException(exception);
            Core.get().shutdown("Failed to load caleche configuration file.");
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
            SentryAPIImpl.getInstance().captureException(exception);
            Core.get().shutdown("Failed to save caleche configuration file.");
        }
    }

}
