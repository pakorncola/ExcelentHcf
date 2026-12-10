package pk.cola.excelentHcf.Claims;

public enum PositionClaim {
    POS1,POS2;

    public PositionClaim reversePos() {
        return this == POS1 ? POS2 : POS1;
    }
}
