package pk.cola.excelentHcf.CustomPotions;

public interface CustomPotionEffectHandler {

    /**
     * Se ejecuta al aplicar un efecto que no estaba activo.
     */
    default void onApply(ActiveCustomPotionEffect effect) {}

    /**
     * Se ejecuta al reaplicar un efecto que ya estaba activo.
     */
    default void onRefresh(ActiveCustomPotionEffect effect) {}

    /**
     * Se ejecuta en cada tick mientras el efecto siga activo.
     */
    default void onTick(ActiveCustomPotionEffect effect) {}

    /**
     * Se ejecuta cada intervalTicks ticks.
     */
    default void onInterval(ActiveCustomPotionEffect effect) {}

    /**
     * Se ejecuta únicamente cuando la duración llega a cero.
     */
    default void onExpire(ActiveCustomPotionEffect effect) {}

    /**
     * Se ejecuta al eliminar el efecto antes de su expiración natural.
     */
    default void onRemove(
            ActiveCustomPotionEffect effect,
            RemovalReason reason
    ) {}

    enum RemovalReason {
        MANUAL,
        DISCONNECT,
        REPLACED,
        SHUTDOWN
    }
}
