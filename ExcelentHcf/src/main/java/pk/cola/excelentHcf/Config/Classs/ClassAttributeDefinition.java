package pk.cola.excelentHcf.Config.Classs;

public final class ClassAttributeDefinition {

    private final double value;
    private final AttributeOperation operation;

    public ClassAttributeDefinition(
            double value,
            AttributeOperation operation
    ) {
        this.value = value;
        this.operation = operation;
    }

    public double getValue() {
        return value;
    }

    public AttributeOperation getOperation() {
        return operation;
    }
}