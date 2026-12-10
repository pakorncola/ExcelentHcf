package pk.cola.excelentHcf.Comandos;

import pk.cola.excelentHcf.Excepciones.Faction.ExceptionFaction;
import pk.cola.excelentHcf.Excepciones.Faction.FactionExceptionHandler;
import pk.cola.excelentHcf.Servicios.FactionPermissionService;

public final class FactionCommandExecutor {

    private FactionCommandExecutor() {
    }

    public static void execute(
            FactionCommandContext context,
            Runnable action
    ) {

        try {

            FactionPermissionService.check(context);

            action.run();

        } catch (ExceptionFaction exception) {

            FactionExceptionHandler.handle(
                    context,
                    exception
            );

        } catch (Exception exception) {

            exception.printStackTrace();

            FactionExceptionHandler.handleUnexpected(
                    context
            );
        }
    }
}
