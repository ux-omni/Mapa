package ux.omni.vanillalib.api.entity.attributes;

public class Attributes {
    // Standard Minecraft Attributes
    public static final Attribute MOVEMENT_SPEED = new Attribute("attribute.name.movement_speed", 0.7);
    public static final Attribute MAX_HEALTH = new Attribute("attribute.name.max_health", 20.0);

    // Custom VanillaLib Attributes for BTA
    public static final Attribute REACH_DISTANCE = new Attribute("attribute.name.reach_distance", 4.5);
    public static final Attribute MINECART_SPEED = new Attribute("attribute.name.minecart_speed", 0.4);
    public static final Attribute NOCLIP = new Attribute("attribute.name.noclip", 0.0); // 0 = off, 1 = on
    public static final Attribute BLOCK_BREAK_SPEED = new Attribute("attribute.name.block_break_speed", 1.0); // 1.0 = нормальная скорость
    public static final Attribute FULLBRIGHT = new Attribute("attribute.name.fullbright", 0.0); // 0 = off, 1 = on
}
