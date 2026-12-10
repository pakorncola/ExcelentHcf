package pk.cola.excelentHcf.Storage;

import java.util.ArrayList;
import java.util.List;

public class StorageNode {
    private final String name;
    private final StorageNode parent;
    private final List<StorageNode> children = new ArrayList<>();

    public StorageNode(String name) {
        this(name, null);
    }

    private StorageNode(String name, StorageNode parent) {
        this.name = name;
        this.parent = parent;
    }

    public StorageNode child(String name) {
        StorageNode child = new StorageNode(name, this);
        children.add(child);
        return child;
    }

    public String name() {
        return name;
    }

    public StorageNode parent() {
        return parent;
    }

    public List<StorageNode> children() {
        return List.copyOf(children);
    }

    public String[] pathSegments() {
        List<String> segments = new ArrayList<>();

        StorageNode current = this;

        while (current != null && current.parent != null) {
            segments.add(current.name);
            current = current.parent;
        }

        java.util.Collections.reverse(segments);

        return segments.toArray(String[]::new);
    }
}
