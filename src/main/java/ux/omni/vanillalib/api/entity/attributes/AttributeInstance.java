package ux.omni.vanillalib.api.entity.attributes;

public class AttributeInstance {
    private final Attribute attribute;
    private double baseValue;

    public AttributeInstance(Attribute attribute) {
        this.attribute = attribute;
        this.baseValue = attribute.getDefaultValue();
    }

    public double getValue() { return baseValue; }
    public void setBaseValue(double value) { this.baseValue = value; }
}
