package pk.cola.excelentHcf.Classes;

import org.bukkit.entity.Player;
import pk.cola.excelentHcf.Config.Classs.ClassDefinition;
import pk.cola.excelentHcf.Player.PlayerClassStorage;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class PlayerClassService {

    /*private final Map<String, ClassDefinition> definitions;
    //private final PlayerClassStorage storage;
    private final ClassAttributeService attributeService;

    public PlayerClassService(ClassAttributeService attributeService) {
        this.attributeService = attributeService;

    }

    public boolean setClass(UUID playerId, String classId) {
        String normalizedId = normalize(classId);

        if (!definitions.containsKey(normalizedId)) {
            return false;
        }

        //torage.setClassId(playerId, normalizedId);

        Player player = org.bukkit.Bukkit.getPlayer(playerId);
        if (player != null) {
            attributeService.apply(player, normalizedId);
        }

        return true;
    }

   /* public Optional<String> getClassId(UUID playerId) {
        return storage.getClassId(playerId);
    }

    public Optional<ClassDefinition> getClassDefinition(UUID playerId) {
        return getClassId(playerId)
                .map(definitions::get);
    }

    public boolean hasClass(UUID playerId) {
        return getClassDefinition(playerId).isPresent();
    }

    public boolean removeClass(UUID playerId) {
        boolean hadClass = storage.getClassId(playerId).isPresent();

        Player player = org.bukkit.Bukkit.getPlayer(playerId);
        if (player != null) {
            attributeService.removeManagedModifiers(player);
        }

        storage.removeClass(playerId);
        return hadClass;
    }

    public void refreshClass(Player player) {
        getClassId(player.getUniqueId()).ifPresentOrElse(
                classId -> attributeService.apply(player, classId),
                () -> attributeService.removeManagedModifiers(player)
        );
    }

    public void save() {
        storage.save();
    }

    private String normalize(String classId) {
        return classId == null
                ? ""
                : classId.trim().toLowerCase(Locale.ROOT);
    }*/
}
