package pk.cola.excelentHcf.Storage;

public final class StorageTree {

    private StorageTree() {
    }

    public static final StorageNode ROOT = new StorageNode("");

    public static final StorageNode FACTION =
            ROOT.child("Faction");

    public static final StorageNode FACTIONS =
            FACTION.child("Factions");

    public static final StorageNode MEMBERS =
            FACTION.child("Members");

    public static final StorageNode DTRS =
            FACTION.child("Dtrs");
    public static final StorageNode PLAYERS =
            ROOT.child("Players");
}
