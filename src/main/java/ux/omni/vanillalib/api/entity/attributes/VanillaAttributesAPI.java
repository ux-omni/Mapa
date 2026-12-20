package ux.omni.vanillalib.api.entity.attributes;

import net.minecraft.core.entity.Entity;

import java.util.HashMap;
import java.util.Map;

public class VanillaAttributesAPI {
    private static final Map<Integer, Map<Attribute, AttributeInstance>> ENTITY_ATTRIBUTES = new HashMap<>();

    public static AttributeInstance get(Entity entity, Attribute attribute) {
        Map<Attribute, AttributeInstance> map = ENTITY_ATTRIBUTES.computeIfAbsent(entity.id, k -> new HashMap<>());
        return map.computeIfAbsent(attribute, k -> new AttributeInstance(attribute));
    }

    public static double getValue(Entity entity, Attribute attribute) {
        return get(entity, attribute).getValue();
    }

    public static void setValue(Entity entity, Attribute attribute, double value) {
        get(entity, attribute).setBaseValue(value);
    }
}
