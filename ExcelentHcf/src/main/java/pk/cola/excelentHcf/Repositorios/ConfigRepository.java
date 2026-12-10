package pk.cola.excelentHcf.Repositorios;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Path;

public final class ConfigRepository {

    private final ObjectMapper mapper;

    public ConfigRepository(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public <T> T load(Path file, Class<T> type) throws IOException {

        return mapper.readValue(file.toFile(), type);
    }

    public <T> void save(Path file, T object) throws IOException {
        mapper.writeValue(file.toFile(), object);
    }
}
