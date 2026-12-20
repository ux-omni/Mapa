package ux.omni.vanillalib.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.net.command.ClientCommandSource;
import net.minecraft.core.net.command.CommandManager;
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.core.net.command.TextFormatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ux.omni.vanillalib.api.commands.VanillaCommands;

@Mixin(value = CommandManager.class, remap = false)
public abstract class CommandManagerMixin {
    @Shadow private CommandDispatcher<CommandSource> DISPATCHER;

    @Unique
    private static final CommandDispatcher<CommandSource> vanillalib$clientDispatcher = new CommandDispatcher<>();
    @Unique
    private static boolean vanillalib$initialized = false;

    @Unique
    private void vanillalib$ensureInitialized() {
        if (!vanillalib$initialized) {
            VanillaCommands.registerClientToDispatcher(vanillalib$clientDispatcher);
            vanillalib$initialized = true;
        }
    }

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private void vanillalib$interceptExecute(String s, CommandSource source, CallbackInfoReturnable<Integer> cir) {
        vanillalib$ensureInitialized();

        String command = s.startsWith("/") ? s.substring(1) : s;
        String name = command.split(" ")[0];

        if (vanillalib$clientDispatcher.getRoot().getChild(name) != null) {
            try {
                // Если мы на сервере, source может быть не тем, что нам нужно
                // Используем ClientCommandSource для гарантии работы на клиенте
                CommandSource targetSource = source;
                if (source == null || source.getSender() == null) {
                    targetSource = new ClientCommandSource(Minecraft.getMinecraft());
                }

                int result = vanillalib$clientDispatcher.execute(command, targetSource);
                cir.setReturnValue(result);
            } catch (CommandSyntaxException e) {
                Minecraft.getMinecraft().hudIngame.addChatMessage(TextFormatting.Base.RED + e.getMessage());
                cir.setReturnValue(0);
            } catch (Exception e) {
                Minecraft.getMinecraft().hudIngame.addChatMessage(TextFormatting.Base.RED + "Client command error: " + e.getMessage());
                e.printStackTrace();
                cir.setReturnValue(0);
            }
        }
    }

    @Inject(method = "getDispatcher", at = @At("RETURN"))
    private void vanillalib$onGetDispatcher(CallbackInfoReturnable<CommandDispatcher<CommandSource>> cir) {
        vanillalib$ensureInitialized();
        VanillaCommands.registerClientToDispatcher(cir.getReturnValue());
    }
}
