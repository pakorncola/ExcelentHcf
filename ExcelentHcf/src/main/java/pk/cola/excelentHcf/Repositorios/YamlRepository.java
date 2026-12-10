package pk.cola.excelentHcf.Repositorios;

import pk.cola.excelentHcf.Storage.StorageNode;
import pk.cola.excelentHcf.Storage.YamlFileManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class YamlRepository<T> {

    private final YamlFileManager fileManager;
    private final StorageNode node;
    private final Class<T> type;

    public YamlRepository(
            YamlFileManager fileManager,
            StorageNode node,
            Class<T> type
    ) {
        this.fileManager = fileManager;
        this.node = node;
        this.type = type;
    }

    public void save(String name, T value) throws IOException {

        fileManager.save(node, name, value);
    }

    public T load(String id) throws IOException {

        return fileManager.load(node, id, type);
    }

    public boolean exists(String id) {

        return fileManager.exists(node, id);
    }

    public boolean delete(String id) throws IOException {

        return fileManager.delete(node, id);
    }

    public List<T> loadAll() throws IOException {

        List<T> result = new ArrayList<>();

        try (var files = fileManager.files(node)) {

            files.forEach(path -> {

                try {

                    String fileName = path.getFileName()
                            .toString();

                    String id = fileName.substring(
                            0,
                            fileName.length() - 4
                    );

                    T value = fileManager.load(
                            node,
                            id,
                            type
                    );

                    if (value != null) {
                        result.add(value);
                    }

                } catch (IOException exception) {
                    throw new RuntimeException(
                            "Could not load YAML file: " + path,
                            exception
                    );
                }
            });
        }

        return result;
    }
}
