package ux.omni.vanillalib.api.commands.defaults;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentTypeDouble;
import net.minecraft.client.Minecraft;
import net.minecraft.core.net.command.CommandSource;
import ux.omni.vanillalib.api.commands.VanillaCommands;
import ux.omni.vanillalib.api.entity.attributes.Attributes;
import ux.omni.vanillalib.api.entity.attributes.VanillaAttributesAPI;

public class TestReachCommand {
    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            VanillaCommands.literal("reach")
                .then(VanillaCommands.argument("distance", ArgumentTypeDouble.doubleArg(0.0, 1024.0))
                    .executes(context -> {
                        double distance = ArgumentTypeDouble.getDouble(context, "distance");
                        Minecraft mc = Minecraft.getMinecraft();
                        if (mc.thePlayer != null) {
                            VanillaAttributesAPI.setValue(mc.thePlayer, Attributes.REACH_DISTANCE, distance);
                            context.getSource().sendMessage("§a[VanillaLib]§r Client reach set to " + distance);
                        }
                        return 1;
                    })
                )
        );
    }
}
