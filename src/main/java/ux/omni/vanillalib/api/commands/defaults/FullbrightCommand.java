package ux.omni.vanillalib.api.commands.defaults;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentTypeBool;
import net.minecraft.client.Minecraft;
import net.minecraft.core.net.command.CommandSource;
import ux.omni.vanillalib.api.commands.VanillaCommands;
import ux.omni.vanillalib.api.entity.attributes.Attributes;
import ux.omni.vanillalib.api.entity.attributes.VanillaAttributesAPI;

public class FullbrightCommand {
    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            VanillaCommands.literal("fullbright")
                .executes(context -> {
                    Minecraft mc = Minecraft.getMinecraft();
                    if (mc.thePlayer != null) {
                        boolean currentState = VanillaAttributesAPI.getValue(mc.thePlayer, Attributes.FULLBRIGHT) > 0.0;
                        boolean newState = !currentState;
                        VanillaAttributesAPI.setValue(mc.thePlayer, Attributes.FULLBRIGHT, newState ? 1.0 : 0.0);
                        context.getSource().sendMessage("§a[VanillaLib]§r Fullbright set to " + newState);
                        return 1;
                    }
                    context.getSource().sendMessage("§c[VanillaLib]§r Fullbright command only works for local player.");
                    return 0;
                })
                .then(VanillaCommands.argument("state", ArgumentTypeBool.bool())
                    .executes(context -> {
                        boolean state = ArgumentTypeBool.getBool(context, "state");
                        Minecraft mc = Minecraft.getMinecraft();
                        if (mc.thePlayer != null) {
                            VanillaAttributesAPI.setValue(mc.thePlayer, Attributes.FULLBRIGHT, state ? 1.0 : 0.0);
                            context.getSource().sendMessage("§a[VanillaLib]§r Fullbright set to " + state);
                        }
                        return 1;
                    })
                )
        );
    }
}
