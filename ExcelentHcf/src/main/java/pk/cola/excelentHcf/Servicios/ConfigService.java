package pk.cola.excelentHcf.Servicios;

import pk.cola.excelentHcf.Config.PluginConfig;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Repositorios.ConfigRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigService {

    private final ConfigRepository repository;
    private final Path configFile;

    private PluginConfig config;

    public ConfigService(ConfigRepository repository, Path dataFolder) {
        this.repository = repository;
        this.configFile = dataFolder.resolve("config.yml");
    }

    public void load() {

        try {

            ensureFileExists();

            this.config = repository.load(
                    configFile,
                    PluginConfig.class
            );

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Could not load config.yml",
                    exception
            );
        }
    }

    private void ensureFileExists() throws IOException {

        if (Files.exists(configFile)) {
            return;
        }
        Files.createDirectories(configFile.getParent());
        ExcelentHcf.getInstance().saveResource(
                "config.yml",
                false
        );

        // Aquí posteriormente puedes copiar el config.yml
        // incluido dentro del JAR.
    }

    public PluginConfig getConfig() {

        if (config == null) {
            throw new IllegalStateException(
                    "Configuration has not been loaded"
            );
        }

        return config;
    }

    public void reload() {
        load();
    }
}
