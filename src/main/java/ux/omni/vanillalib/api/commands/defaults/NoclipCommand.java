package ux.omni.vanillalib.api.commands.defaults;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentTypeBool;
import net.minecraft.client.Minecraft;
import net.minecraft.core.net.command.CommandSource;
import ux.omni.vanillalib.api.commands.VanillaCommands;
import ux.omni.vanillalib.api.entity.player.IPlayerNoclip; // Предполагаем, что такой интерфейс будет создан

public class NoclipCommand {
    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            VanillaCommands.literal("nc")
                .executes(context -> {
                    Minecraft mc = Minecraft.getMinecraft();
                    if (mc.thePlayer instanceof IPlayerNoclip playerNoclip) {
                        boolean newState = !playerNoclip.vanillalib$isNoclipEnabled();
                        playerNoclip.vanillalib$setNoclipEnabled(newState);
                        context.getSource().sendMessage("§a[VanillaLib]§r Noclip set to " + newState);
                        return 1;
                    }
                    context.getSource().sendMessage("§c[VanillaLib]§r Noclip command only works for local player.");
                    return 0;
                })
                .then(VanillaCommands.argument("state", ArgumentTypeBool.bool())
                    .executes(context -> {
                        boolean state = ArgumentTypeBool.getBool(context, "state");
                        Minecraft mc = Minecraft.getMinecraft();
                        if (mc.thePlayer instanceof IPlayerNoclip playerNoclip) {
                            playerNoclip.vanillalib$setNoclipEnabled(state);
                            context.getSource().sendMessage("§a[VanillaLib]§r Noclip set to " + state);
                            return 1;
                        }
                        context.getSource().sendMessage("§c[VanillaLib]§r Noclip command only works for local player.");
                        return 0;
                    })
                )
        );
    }
}
