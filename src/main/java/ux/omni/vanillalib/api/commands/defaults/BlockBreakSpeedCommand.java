package ux.omni.vanillalib.api.commands.defaults;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentTypeDouble;
import net.minecraft.client.Minecraft;
import net.minecraft.core.net.command.CommandSource;
import ux.omni.vanillalib.api.commands.VanillaCommands;
import ux.omni.vanillalib.api.entity.attributes.Attributes;
import ux.omni.vanillalib.api.entity.attributes.VanillaAttributesAPI;

public class BlockBreakSpeedCommand {
    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            VanillaCommands.literal("break_speed")
                .then(VanillaCommands.argument("value", ArgumentTypeDouble.doubleArg(0.0, 100.0)) // Ограничим значение от 0.0 до 100.0 (100x нормальной скорости)
                    .executes(context -> {
                        double speedValue = ArgumentTypeDouble.getDouble(context, "value");
                        Minecraft mc = Minecraft.getMinecraft();
                        if (mc.thePlayer != null) {
                            VanillaAttributesAPI.setValue(mc.thePlayer, Attributes.BLOCK_BREAK_SPEED, speedValue);
                            context.getSource().sendMessage("§a[VanillaLib]§r Block break speed set to " + speedValue);
                        }
                        return 1;
                    })
                )
        );
    }
}
