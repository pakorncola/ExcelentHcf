package pk.cola.excelentHcf.Storage;

public enum StorageType {

    FACTIONS(StorageTree.FACTIONS),
    MEMBERS(StorageTree.MEMBERS),
    DTRS(StorageTree.DTRS);

    private final StorageNode node;

    StorageType(StorageNode node) {
        this.node = node;
    }

    public StorageNode node() {
        return node;
    }
}
