package ux.omni.vanillalib.api.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.core.net.command.CommandSource;

import java.util.ArrayList;
import java.util.List;

/**
 * Interface for registering purely client-side commands.
 */
@FunctionalInterface
public interface ClientCommandRegistrationCallback {
    List<ClientCommandRegistrationCallback> LISTENERS = new ArrayList<>();

    void register(CommandDispatcher<CommandSource> dispatcher);

    static void register(ClientCommandRegistrationCallback callback) {
        LISTENERS.add(callback);
    }

    static void runAll(CommandDispatcher<CommandSource> dispatcher) {
        for (ClientCommandRegistrationCallback listener : LISTENERS) {
            listener.register(dispatcher);
        }
    }
}
