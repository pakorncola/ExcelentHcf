package pk.cola.excelentHcf.Excepciones.Types;

import pk.cola.excelentHcf.Excepciones.Faction.FactionError;

public enum FactionBusinessError implements FactionError {

    INVALID_NAME(
            "El nombre de la faction no es válido."
    ),

    NAME_ALREADY_EXISTS(
            "Ya existe una faction con ese nombre."
    ),

    FACTION_NOT_FOUND(
            "La faction no existe."
    ),

    PLAYER_ALREADY_IN_FACTION(
            "Ya perteneces a una faction."
    ),

    PLAYER_NOT_IN_FACTION(
            "No perteneces a ninguna faction."
    ),

    PLAYER_NOT_MEMBER(
            "El jugador no pertenece a la faction."
    ),

    PLAYER_ALREADY_MEMBER(
            "El jugador ya pertenece a la faction."
    ),

    PLAYER_ALREADY_INVITE("El jugador ya fue invitado"),
    PLAYER_EXPIRED_INVITATION("La invitacion expiro"),
    PLAYER_EQUALS_INVITER("No puedes invitarte a tu mismo"),
    PLAYER_NO_INVITATION("No tienes invitaciones de esta Faction"),
    MAX_MEMBER_FACTION("La Faction esta llena"),
    PLAYER_NO_EXITS("El jugador indicado no existe"),
    FACTION_NO_MAXDTR("La Faction no tiene el Dtr al maximo"),
    PLAYER_INEQUALSFACTION("El jugador no es miembro de tu faction"),
    PLAYER_AUTOKICK("No puedes Kikearte a ti mismo"),
    FACTION_ECONOMY_PERCENTAGE_INVALID("El porcentaje debe estar entre 0 y 100"),
    FACTION_ECONOMY_INVALID_NUM("No es un valor valido"),
    FACTION_ECONOMY_NO_DOUBLES("Usa un numero intero"),
    PLAYER_NO_ENOUGH_MONEY("No hay dinero suficiente"),
    FACTION_NO_MONEY("No hay dinero suficiente en la Faction"),
    FACTION_MAX_PROMOTE("No puedes ascender mas a este jugador"),
    FACTION_MAX_DEMOTE("No puedes descender mas a este jugador"),
    FACTION_AUTOPROMOTE("No puedes promoverte a ti mismo"),
    FACTION_AUTO_DEMOTE("No puedes demotearte a ti mismo"),
    FACTION_AUTO_SETLEADER(" no puedes darte lider a ti mismo"),
    FACTION_NO_PROMOTE("No puedes promover a jugador con rol mayor al tuyo"),
    FACTION_NO_DEMOTE("No puedes demotear a jugador con rol mayor al tuyo"),
    PLAYER_NOTLEADER("No eres el lider"),
    PLAYER_HAVE_WANDCLAIM("Ya tienes la hoz para claimear"),
    FACTION_NOLEADER_DEMOTE("No puedes demotear al lider"),
    FACTION_NOLEADER_PROMOTE("No puedes promover al lider"),
    FACTION_NOMAXROL("El jugador a ser lider debe ser un rango menor al lider"),
    FACTION_EXIST_CLAIM("Ya existe el claim"),
    FACTION_NOEXIST_CLAIM("No existe el claim"),
    PLAYER_NOTONLINE("No estas Online; este erorr no deberia existir wtf"),
    PLAYER_NOT_INREGIONFACTION("no estas en el claim de la Faction"),
    PLAYER_IN_TP("tienes un aliado en teleport a home"),
    FACTION_NO_HOME("No existe un home")

    ;


    private final String message;

    FactionBusinessError(String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
