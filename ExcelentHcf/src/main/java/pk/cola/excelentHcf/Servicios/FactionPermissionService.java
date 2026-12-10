package pk.cola.excelentHcf.Servicios;

import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Excepciones.Faction.ExceptionFaction;
import pk.cola.excelentHcf.Excepciones.Types.FactionCommandError;
import pk.cola.excelentHcf.Excepciones.Types.FactionPermissionError;

public final class FactionPermissionService {

    private FactionPermissionService() {
    }

    public static void check(
            FactionCommandContext context
    ) {

        /*
         * La consola no utiliza permisos Bukkit.
         */
        if (context.isConsole()) {
            return;
        }

        FactionCommandType type = context.getType();

        if (type == null) {

            throw new ExceptionFaction(
                    FactionCommandError.INVALID_COMMAND_CONTEXT
            );
        }

        String permission = getPermission(type);

        if (!context.getPlayer().hasPermission(permission)) {

            throw new ExceptionFaction(
                    FactionPermissionError.NO_PERMISSION
            );
        }
    }

    private static String getPermission(
            FactionCommandType type
    ) {

        return switch (type) {

            //se podria especificar para faction.user pero por ahora asi

            case USER ->
                    "user";

            case HELPER ->
                    "helper";

            case MODERATOR ->
                    "moderator";

            case ADMIN ->
                    "admin";
        };
    }
}
