package pk.cola.excelentHcf.Storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionDtr;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.Player.PlayerClassData;
import pk.cola.excelentHcf.Repositorios.ConfigRepository;
import pk.cola.excelentHcf.Repositorios.YamlRepository;
import pk.cola.excelentHcf.Servicios.ConfigService;

import java.nio.file.Path;

public final class FactionStorage {

    private final YamlFileManager fileManager;
    private final ConfigService configService;
    //private final PlayerClassStorage playerClassStorage;

    private final YamlRepository<Faction> factions;
    private final YamlRepository<FactionMember> members;
    private final YamlRepository<FactionDtr> dtrs;
    private final YamlRepository<PlayerClassData> playerClasses;

    public FactionStorage(Path dataFolder) {

        ObjectMapper mapper = YamlMapper.create();

        this.fileManager = new YamlFileManager(dataFolder, mapper);

        this.factions = new YamlRepository<>(fileManager, StorageTree.FACTIONS, Faction.class);

        this.members = new YamlRepository<>(fileManager, StorageTree.MEMBERS, FactionMember.class);

        this.dtrs = new YamlRepository<>(fileManager, StorageTree.DTRS, FactionDtr.class);

        this.playerClasses = new YamlRepository<>(fileManager, StorageTree.PLAYERS, PlayerClassData.class);

        ConfigRepository configRepository = new ConfigRepository(mapper);
        configService = new ConfigService(configRepository, dataFolder);
        configService.load();
    }
    public ConfigService getConfigService(){
        return configService;
    }

    public YamlRepository<Faction> factions() {
        return factions;
    }

    public YamlRepository<PlayerClassData> playerClasses() {
        return playerClasses;
    }

    public YamlRepository<FactionMember> members() {
        return members;
    }

    public YamlRepository<FactionDtr> dtrs() {
        return dtrs;
    }
}
