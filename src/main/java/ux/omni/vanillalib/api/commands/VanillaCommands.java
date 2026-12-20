package ux.omni.vanillalib.api.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilderLiteral;
import com.mojang.brigadier.builder.ArgumentBuilderRequired;
import net.minecraft.core.net.command.CommandManager;
import net.minecraft.core.net.command.CommandSource;
import ux.omni.vanillalib.VanillaLib; // Импортируем VanillaLib
import ux.omni.vanillalib.api.commands.defaults.SpeedCommand;
import ux.omni.vanillalib.api.commands.defaults.TestReachCommand;
import ux.omni.vanillalib.api.commands.defaults.NoclipCommand;
import ux.omni.vanillalib.api.commands.defaults.BlockBreakSpeedCommand;
import ux.omni.vanillalib.api.commands.defaults.FullbrightCommand;
import ux.omni.vanillalib.api.commands.defaults.TeleportCommand;
import ux.omni.vanillalib.api.commands.defaults.TeleportSelfCommand;
import ux.omni.vanillalib.api.commands.defaults.TopCommand; // Импортируем TopCommand
import ux.omni.vanillalib.api.commands.defaults.BottomCommand; // Импортируем BottomCommand

import java.util.ArrayList;
import java.util.List;

public class VanillaCommands {
    private static final List<CommandRegistrationCallback> CLIENT_COMMANDS = new ArrayList<>();

    // Статический блок для регистрации клиентских команд
    static {
        registerClient(TestReachCommand::register);
        registerClient(SpeedCommand::register);
        registerClient(NoclipCommand::register);
        registerClient(BlockBreakSpeedCommand::register);
        registerClient(FullbrightCommand::register);
        registerClient(TeleportCommand::register);
        registerClient(TeleportSelfCommand::register);
        registerClient(TopCommand::register); // Регистрируем TopCommand
        registerClient(BottomCommand::register); // Регистрируем BottomCommand
    }

    public static void register(CommandRegistrationCallback callback) {
        CommandManager.registerCommand(callback::register);
    }

    public static void registerClient(CommandRegistrationCallback callback) {
        CLIENT_COMMANDS.add(callback);
    }

    public static void registerClientToDispatcher(CommandDispatcher<CommandSource> dispatcher) {
        for (CommandRegistrationCallback callback : CLIENT_COMMANDS) {
            callback.register(dispatcher);
        }
    }

    public static ArgumentBuilderLiteral<CommandSource> literal(String name) {
        return ArgumentBuilderLiteral.literal(name);
    }

    public static <T> ArgumentBuilderRequired<CommandSource, T> argument(String name, ArgumentType<T> type) {
        return ArgumentBuilderRequired.argument(name, type);
    }

    public static boolean isClientCommand(String name) {
        // Используем уже инициализированный CLIENT_COMMAND_DISPATCHER из VanillaLib
        return VanillaLib.CLIENT_COMMAND_DISPATCHER.getRoot().getChild(name) != null;
    }
}
