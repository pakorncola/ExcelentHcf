package pk.cola.excelentHcf.Storage;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public final class YamlFileManager {

    private final Path dataFolder;
    private final ObjectMapper mapper;

    public YamlFileManager(Path dataFolder, ObjectMapper mapper) {
        this.dataFolder = dataFolder;
        this.mapper = mapper;
    }

    public Path resolve(StorageNode node) {

        Path path = dataFolder;

        for (String segment : node.pathSegments()) {
            path = path.resolve(segment);
        }

        return path;
    }

    public Path resolve(StorageNode node, String fileName) {

        return resolve(node).resolve(fileName + ".yml");
    }

    public void createDirectory(StorageNode node) throws IOException {

        Files.createDirectories(resolve(node));
    }

    public <T> void save(StorageNode node, String fileName, T value) throws IOException {

        Path directory = resolve(node);

        Files.createDirectories(directory);

        Path file = directory.resolve(fileName + ".yml");

        mapper.writeValue(file.toFile(), value);
    }

    public <T> T load(
            StorageNode node,
            String fileName,
            Class<T> type
    ) throws IOException {

        Path file = resolve(node, fileName);

        if (!Files.exists(file)) {
            return null;
        }

        return mapper.readValue(file.toFile(), type);
    }

    public boolean exists(
            StorageNode node,
            String fileName
    ) {

        return Files.exists(resolve(node, fileName));
    }

    public boolean delete(
            StorageNode node,
            String fileName
    ) throws IOException {

        return Files.deleteIfExists(
                resolve(node, fileName)
        );
    }

    public Stream<Path> files(StorageNode node) throws IOException {

        Path directory = resolve(node);

        if (!Files.exists(directory)) {
            return Stream.empty();
        }

        return Files.list(directory)
                .filter(Files::isRegularFile)
                .filter(path -> path.getFileName()
                        .toString()
                        .endsWith(".yml"));
    }
}
