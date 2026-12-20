package ux.omni.vanillalib.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.chat.ScreenChat;
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.core.net.command.TextFormatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.vanillalib.api.commands.VanillaCommands;

@Mixin(value = ScreenChat.class, remap = false)
public abstract class ScreenChatMixin extends Screen {
    @Shadow public String message;

    @Unique
    private static final CommandDispatcher<CommandSource> vanillalib$clientDispatcher = new CommandDispatcher<>();
    @Unique
    private static boolean vanillalib$initialized = false;

    @Inject(method = "sendMessage", at = @At("HEAD"), cancellable = true)
    private void vanillalib$onSendMessage(CallbackInfo ci) {
        if (this.message == null) return;
        String s = this.message.trim();
        if (s.isEmpty()) return;

        if (!vanillalib$initialized) {
            VanillaCommands.registerClientToDispatcher(vanillalib$clientDispatcher);
            vanillalib$initialized = true;
        }

        if (s.startsWith("/")) {
            String command = s.substring(1);
            String name = command.split(" ")[0];

            if (vanillalib$clientDispatcher.getRoot().getChild(name) != null) {
                try {
                    if (this.mc.thePlayer != null) {
                        vanillalib$clientDispatcher.execute(command, (CommandSource) this.mc.thePlayer);
                    }
                } catch (CommandSyntaxException e) {
                    this.mc.hudIngame.addChatMessage(TextFormatting.Base.RED + e.getMessage());
                } catch (Exception e) {
                    this.mc.hudIngame.addChatMessage(TextFormatting.Base.RED + "Internal client error");
                    e.printStackTrace();
                }
                ci.cancel();
                this.mc.displayScreen(null);
            }
        }
    }
}
