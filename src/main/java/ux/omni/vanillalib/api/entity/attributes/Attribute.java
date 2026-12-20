package ux.omni.vanillalib.api.entity.attributes;

public class Attribute {
    private final String descriptionId;
    private final double defaultValue;

    public Attribute(String descriptionId, double defaultValue) {
        this.descriptionId = descriptionId;
        this.defaultValue = defaultValue;
    }

    public double getDefaultValue() { return defaultValue; }
    public String getDescriptionId() { return descriptionId; }
}
