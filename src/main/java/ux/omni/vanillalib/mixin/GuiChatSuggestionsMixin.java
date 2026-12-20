package ux.omni.vanillalib.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.GuiElementChatSuggestions;
import net.minecraft.client.net.command.ClientCommandSource;
import net.minecraft.core.net.command.CommandSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ux.omni.vanillalib.VanillaLib; // Импортируем VanillaLib
import ux.omni.vanillalib.api.commands.VanillaCommands;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Mixin(value = GuiElementChatSuggestions.class, remap = false)
public abstract class GuiChatSuggestionsMixin {
    @Shadow private Minecraft mc;

    // Удаляем эту инъекцию, так как она регистрирует клиентские команды в неправильном диспетчере.
    // @Inject(method = "updateSuggestions", at = @At("HEAD"))
    // private void vanillalib$ensureLocalCommandsVisible(CallbackInfo ci) {
    //     if (this.mc.currentWorld != null) {
    //         CommandDispatcher<CommandSource> dispatcher = this.mc.currentWorld.getCommandManager().getDispatcher();
    //         // В BTA в мультиплеере диспетчер часто пустой. Добавляем наши команды.
    //         VanillaCommands.registerClientToDispatcher(dispatcher);
    //     }
    // }

    @Inject(method = "getCompletionSuggestionsReal", at = @At("RETURN"), cancellable = true)
    private <S> void vanillalib$getClientCommandSuggestions(S source, ParseResults<S> parse, int cursor, CallbackInfoReturnable<CompletableFuture<Suggestions>> cir) {
        String fullInput = parse.getReader().getString();

        if (fullInput.startsWith("/")) {
            // Используем VanillaLib.CLIENT_COMMAND_DISPATCHER для клиентских команд
            CommandDispatcher<CommandSource> clientDispatcher = VanillaLib.CLIENT_COMMAND_DISPATCHER;
            if (clientDispatcher != null) {
                CommandSource brigadierSource = new ClientCommandSource(Minecraft.getMinecraft());

                ParseResults<CommandSource> clientParseResults = clientDispatcher.parse(fullInput.substring(1), brigadierSource);

                CompletableFuture<Suggestions> clientSuggestions = clientDispatcher.getCompletionSuggestions(clientParseResults);

                if (cir.getReturnValue() != null) {
                    CompletableFuture<Suggestions> originalSuggestions = cir.getReturnValue();
                    cir.setReturnValue(originalSuggestions.thenCombine(clientSuggestions, (s1, s2) -> {
                        List<Suggestions> allSuggestions = new ArrayList<>();
                        allSuggestions.add(s1);
                        allSuggestions.add(s2);
                        return Suggestions.merge(fullInput, allSuggestions);
                    }));
                } else {
                    cir.setReturnValue(clientSuggestions);
                }
            }
        }
    }
}
