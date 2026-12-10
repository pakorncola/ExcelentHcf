package pk.cola.excelentHcf.Player;

import pk.cola.excelentHcf.Repositorios.YamlRepository;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class PlayerClassStorage {

    private final YamlRepository<PlayerClassData> repository;
    private final Logger logger;

    private final Map<UUID, PlayerClassData> cache = new HashMap<>();

    public PlayerClassStorage(
            YamlRepository<PlayerClassData> repository,
            Logger logger
    ) {
        this.repository = repository;
        this.logger = logger;
    }

    public void loadAll() {
        cache.clear();

        try {
            for (PlayerClassData data : repository.loadAll()) {
                if (data.getUuid() == null) {
                    logger.warning(
                            "Se encontró un archivo de jugador sin UUID."
                    );
                    continue;
                }

                cache.put(data.getUuid(), data);
            }

            logger.info(
                    "Se cargaron " + cache.size()
                            + " perfiles de clases."
            );
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "No se pudieron cargar los perfiles de clases.",
                    exception
            );
        }
    }

    public PlayerClassData get(UUID uuid) {
        return cache.computeIfAbsent(
                uuid,
                PlayerClassData::create
        );
    }

    public PlayerClassData find(UUID uuid) {
        return cache.get(uuid);
    }

    public void save(UUID uuid) {
        PlayerClassData data = cache.get(uuid);
        if (data == null) {
            return;
        }

        try {
            repository.save(uuid.toString(), data);
        } catch (IOException exception) {
            logger.log(
                    Level.SEVERE,
                    "No se pudo guardar el perfil de " + uuid,
                    exception
            );
        }
    }

    public void saveAll() {
        for (UUID uuid : cache.keySet()) {
            save(uuid);
        }
    }

    public void remove(UUID uuid) {
        cache.remove(uuid);

        try {
            repository.delete(uuid.toString());
        } catch (IOException exception) {
            logger.log(
                    Level.SEVERE,
                    "No se pudo eliminar el perfil de " + uuid,
                    exception
            );
        }
    }

    public int size() {
        return cache.size();
    }
}
