package pk.cola.excelentHcf.Economy;

import dev.jorel.commandapi.arguments.*;
import pk.cola.excelentHcf.Excepciones.Faction.ExceptionFaction;
import pk.cola.excelentHcf.Excepciones.Types.FactionBusinessError;

public class DepositArgument extends CustomArgument<DepositAmount, String> {

    public DepositArgument(String nodeName) {
        super(new GreedyStringArgument(nodeName), info -> {
            String input = info.currentInput().toLowerCase();

            // Caso 1: "all"
            if (input.equals("all")) {
                return new DepositAmount(0, false, true);
            }

            // Caso 2: Porcentaje entero (ej. "50%", "100%")
            if (input.endsWith("%")) {
                String percentStr = input.substring(0, input.length() - 1);
                int percent = parsePositiveInt(percentStr);
                if (percent > 100) {
                    throw new ExceptionFaction(
                            FactionBusinessError.FACTION_ECONOMY_PERCENTAGE_INVALID
                    );
                }
                return new DepositAmount(percent, true, false);
            }

            // Caso 3: Entero positivo
            int value = parsePositiveInt(input);
            return new DepositAmount(value, false, false);
        });
        this.replaceSuggestions(
                ArgumentSuggestions.strings("all", "100%", "50%", "25%", "10%")
        );
    }

    private static int parsePositiveInt(String str) {
        try {
            int value = Integer.parseInt(str);
            if (value <= 0) {
                throw new ExceptionFaction(
                        FactionBusinessError.FACTION_ECONOMY_INVALID_NUM
                );
            }
            return value;
        } catch (NumberFormatException e) {
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_ECONOMY_NO_DOUBLES
            );
        }
    }
}
