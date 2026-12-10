package pk.cola.excelentHcf.Comandos;

import org.bukkit.entity.Player;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;

public final class FactionCommandContext {

    private final CommandSource source;
    private final FactionCommandType type;
    private final Player player;

    private FactionCommandContext(
            CommandSource source,
            FactionCommandType type,
            Player player
    ) {
        this.source = source;
        this.type = type;
        this.player = player;
    }

    public static FactionCommandContext player(
            Player player,
            FactionCommandType type
    ) {
        return new FactionCommandContext(
                CommandSource.PLAYER,
                type,
                player
        );
    }

    public static FactionCommandContext console() {
        return new FactionCommandContext(
                CommandSource.CONSOLE,
                null,
                null
        );
    }

    public CommandSource getSource() {
        return source;
    }

    public FactionCommandType getType() {
        return type;
    }

    public Player getPlayer() {
        return player;
    }

    public boolean isPlayer() {
        return source == CommandSource.PLAYER;
    }

    public boolean isConsole() {
        return source == CommandSource.CONSOLE;
    }
}

