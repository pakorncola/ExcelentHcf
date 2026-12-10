package pk.cola.excelentHcf.Config.Classs;

public final class ClassCombatModifiers {

    private final double physicalDamageReduction;
    private final double projectileDamageReduction;

    private final double physicalDamageBonus;
    private final double projectileDamageBonus;

    private final double physicalCriticalReduction;
    private final double projectileCriticalReduction;

    public ClassCombatModifiers(
            double physicalDamageReduction,
            double projectileDamageReduction,
            double physicalDamageBonus,
            double projectileDamageBonus,
            double physicalCriticalReduction,
            double projectileCriticalReduction
    ) {
        this.physicalDamageReduction = physicalDamageReduction;
        this.projectileDamageReduction = projectileDamageReduction;
        this.physicalDamageBonus = physicalDamageBonus;
        this.projectileDamageBonus = projectileDamageBonus;
        this.physicalCriticalReduction = physicalCriticalReduction;
        this.projectileCriticalReduction = projectileCriticalReduction;
    }

    public double getPhysicalDamageReduction() {
        return physicalDamageReduction;
    }

    public double getProjectileDamageReduction() {
        return projectileDamageReduction;
    }

    public double getPhysicalDamageBonus() {
        return physicalDamageBonus;
    }

    public double getProjectileDamageBonus() {
        return projectileDamageBonus;
    }

    public double getPhysicalCriticalReduction() {
        return physicalCriticalReduction;
    }

    public double getProjectileCriticalReduction() {
        return projectileCriticalReduction;
    }
}