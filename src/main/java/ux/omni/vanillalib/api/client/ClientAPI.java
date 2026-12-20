package ux.omni.vanillalib.api.client;

import net.minecraft.client.Minecraft;
import ux.omni.vanillalib.api.entity.attributes.Attribute;
import ux.omni.vanillalib.api.entity.attributes.Attributes;
import ux.omni.vanillalib.api.entity.attributes.VanillaAttributesAPI;

/**
 * Modern Client-side helper API for devtools.
 */
public class ClientAPI {

    public static void setReach(double distance) {
        if (Minecraft.getMinecraft().thePlayer != null) {
            VanillaAttributesAPI.setValue(Minecraft.getMinecraft().thePlayer, Attributes.REACH_DISTANCE, distance);
        }
    }

    public static void setSpeed(double multiplier) {
        if (Minecraft.getMinecraft().thePlayer != null) {
            VanillaAttributesAPI.setValue(Minecraft.getMinecraft().thePlayer, Attributes.MOVEMENT_SPEED, multiplier);
        }
    }

    public static void setNoClip(boolean enabled) {
        if (Minecraft.getMinecraft().thePlayer != null) {
            VanillaAttributesAPI.setValue(Minecraft.getMinecraft().thePlayer, Attributes.NOCLIP, enabled ? 1.0 : 0.0);
        }
    }
}
