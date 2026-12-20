package ux.omni.vanillalib.api.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.core.net.command.CommandSource;

/**
 * Functional interface for registering commands.
 */
@FunctionalInterface
public interface CommandRegistrationCallback {
    /**
     * Called when commands should be registered.
     * @param dispatcher The Brigadier dispatcher.
     */
    void register(CommandDispatcher<CommandSource> dispatcher);
}
