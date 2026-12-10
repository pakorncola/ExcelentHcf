package pk.cola.excelentHcf.Excepciones.Faction;

import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.ExcelentHcf;


public final class FactionExceptionHandler {

    private FactionExceptionHandler() {
    }

    public static void handle(
            FactionCommandContext context,
            ExceptionFaction exception
    ) {

        String message =
                "§c" + exception.getError().getMessage();

        if (context.isPlayer()) {

            context.getPlayer()
                    .sendMessage(message);

            return;
        }

        ExcelentHcf.getInstance()
                .getLogger()
                .warning(
                        exception.getError().getMessage()
                );
    }

    public static void handleUnexpected(
            FactionCommandContext context
    ) {

        if (context.isPlayer()) {

            context.getPlayer()
                    .sendMessage(
                            "§cOcurrió un error inesperado."
                    );

            return;
        }

        ExcelentHcf.getInstance()
                .getLogger()
                .severe(
                        "Ocurrió un error inesperado ejecutando un comando de Faction."
                );
    }
}
